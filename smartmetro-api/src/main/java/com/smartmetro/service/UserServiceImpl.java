package com.smartmetro.service;

import com.smartmetro.entity.User;
import com.smartmetro.exception.UserNotFoundException;
import com.smartmetro.kafka.producer.MessageProducer;
import com.smartmetro.model.MetroCardTO;
import com.smartmetro.model.UserRequest;
import com.smartmetro.model.UserTO;
import com.smartmetro.model.UserUpdateRequest;
import com.smartmetro.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MessageProducer messageProducer;

    private UserTO mapToUserTO(User user) {
        UserTO userTO = new UserTO();
        userTO.setUserId(user.getUserId());
        userTO.setUserName(user.getUserName());
        userTO.setPassword(user.getPassword());
        userTO.setPhone(user.getPhone());
        userTO.setEmail(user.getEmail());
        userTO.setRole(user.getRole());
        userTO.setDate(user.getDate());

        if (user.getMetroCards() != null) {
            Set<MetroCardTO> metroCardTOSet = user.getMetroCards().stream().map(metroCard -> {
                MetroCardTO metroCardTO = new MetroCardTO();
                metroCardTO.setCardId(metroCard.getCardId());
                metroCardTO.setCardNumber(metroCard.getCardNumber());
                metroCardTO.setBalance(metroCard.getBalance());
                metroCardTO.setIssuedDate(metroCard.getIssuedDate());
                metroCardTO.setStatus(metroCard.getStatus());
                return metroCardTO;
            }).collect(Collectors.toSet());

            userTO.setMetroCards(metroCardTOSet);
        }

        return userTO;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public List<UserTO> findAllUsers() throws UserNotFoundException {
        log.info("Inside the UserServiceImpl.findAllUsers");
        List<User> users = userRepository.findAll();

        if (users == null || users.isEmpty()) {
            log.warn("No users found in findAllUsers");
            throw new UserNotFoundException("Users are empty");
        }

        List<UserTO> userTOS = users.stream().map(this::mapToUserTO).toList();
        log.info("Total Users Found: {}", userTOS.size());
        return userTOS;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Override
    public UserTO findUserByID(int id) throws UserNotFoundException {
        log.info("Inside the UserServiceImpl.findUserByID for id={}", id);
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            log.warn("User not found with id={}", id);
            throw new UserNotFoundException("User not found with id: " + id);
        }
        return mapToUserTO(userOpt.get());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Override
    public List<UserTO> findUserByName(String name) throws UserNotFoundException {
        log.info("Inside the UserServiceImpl.findUserByName for name={}", name);
        List<User> users = userRepository.findByUserName(name);
        if (users == null || users.isEmpty()) {
            log.warn("No users found with userName={}", name);
            throw new UserNotFoundException("User not found with name: " + name);
        }
        List<UserTO> userTOS = users.stream().map(this::mapToUserTO).toList();
        log.info("Total Users Found: {}", userTOS.size());
        return userTOS;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public String deleteUserById(int id) throws UserNotFoundException {
        log.info("Inside the UserServiceImpl.deleteUserById for id={}", id);
        if (!userRepository.existsById(id)) {
            log.warn("Cannot delete; user not found with id={}", id);
            throw new UserNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
        return "User details are deleted";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @Transactional
    public String deleteUserByName(String name) throws UserNotFoundException {
        log.info("Inside the UserServiceImpl.deleteUserByName for name={}", name);
        List<User> users = userRepository.findByUserName(name);
        if (users == null || users.isEmpty()) {
            log.warn("Cannot delete; user not found with name={}", name);
            throw new UserNotFoundException("User not found with name: " + name);
        }
        userRepository.deleteByName(name);
        return "User data are deleted";
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Override
    @Transactional
    public int save(UserRequest userRequest) throws UserNotFoundException {
        log.info("Inside the UserServiceImpl.save, user={}", userRequest);
        User user = new User();
        if (userRequest.getUserName() != null) {
            user.setUserName(userRequest.getUserName());
        }
        if (userRequest.getPassword() != null) {
            user.setPassword(userRequest.getPassword());
        }
        if (userRequest.getEmail() != null) {
            user.setEmail(userRequest.getEmail());
        }
        if (userRequest.getRole() != null) {
            user.setRole(userRequest.getRole());
        }
        user.setDate(userRequest.getDate() != null ? userRequest.getDate() : LocalDate.now());
        if (userRequest.getPhone() != null) {
            user.setPhone(userRequest.getPhone());
        }

        User savedUser = userRepository.save(user);
        messageProducer.sendMessage(mapToUserTO(savedUser));
        return savedUser.getUserId();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Override
    @Transactional
    public int update(int userId, UserUpdateRequest userTO) throws UserNotFoundException {
        log.info("Inside the UserServiceImpl.update, userId={}, userTO={}", userId, userTO);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("User not found with id: {}", userId);
                    return new UserNotFoundException("User not found with id: " + userId);
                });

        if (userTO.getUserName() != null && !userTO.getUserName().trim().isEmpty()) {
            user.setUserName(userTO.getUserName());
        }
        if (userTO.getPassword() != null && !userTO.getPassword().trim().isEmpty()) {
            user.setPassword(userTO.getPassword());
        }
        if (userTO.getEmail() != null && !userTO.getEmail().trim().isEmpty()) {
            user.setEmail(userTO.getEmail());
        }
        if (userTO.getPhone() != null) {
            user.setPhone(userTO.getPhone());
        }
        if (userTO.getRole() != null && !userTO.getRole().trim().isEmpty()) {
            user.setRole(userTO.getRole());
        }

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully with id: {}", updatedUser.getUserId());
        messageProducer.sendMessage(mapToUserTO(updatedUser));

        return updatedUser.getUserId();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public List<UserTO> findUsersByBetwen(LocalDate startDate, LocalDate endDate) throws UserNotFoundException {
        log.info("Inside the UserServiceImpl.findUsersByBetwen for {} to {}", startDate, endDate);
        List<User> users = userRepository.findByDateBetween(startDate, endDate);
        if (users == null || users.isEmpty()) {
            log.warn("No users found between {} and {}", startDate, endDate);
            throw new UserNotFoundException("Users are empty");
        }

        List<UserTO> userTOS = users.stream().map(this::mapToUserTO).toList();
        log.info("Total Users Found: {}", userTOS.size());
        return userTOS;
    }
}