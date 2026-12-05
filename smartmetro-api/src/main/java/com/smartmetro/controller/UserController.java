package com.smartmetro.controller;

import com.smartmetro.exception.UserNotFoundException;
import com.smartmetro.kafka.producer.MessageProducer;
import com.smartmetro.model.UserRequest;
import com.smartmetro.model.UserTO;
import com.smartmetro.model.UserUpdateRequest;
import com.smartmetro.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private MessageProducer messageProducer;

    @GetMapping
    public ResponseEntity<List<UserTO>> getAllUsers() {
        log.info("Inside the getAllUsers method");
        try {
            List<UserTO> users = userService.findAllUsers();
            return ResponseEntity.ok(users);
        } catch (UserNotFoundException e) {
            log.warn("Users not found: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Unexpected error in getAllUsers", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserTO> getUserById(@PathVariable Integer id) {
        log.info("Inside the getUserById method for id={}", id);
        try {
            UserTO userTO = userService.findUserByID(id);
            return ResponseEntity.ok(userTO);
        } catch (UserNotFoundException e) {
            log.warn("User not found with id={}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Unexpected error in getUserById for id={}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/userName")
    public ResponseEntity<List<UserTO>> getUserByName(@RequestParam String userName) {
        log.info("Inside the getUserByName method for userName={}", userName);
        try {
            List<UserTO> users = userService.findUserByName(userName);
            return ResponseEntity.ok(users);
        } catch (UserNotFoundException e) {
            log.warn("User not found with userName={}: {}", userName, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Unexpected error in getUserByName for userName={}", userName, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUserById(@PathVariable Integer id) {
        log.info("Inside the deleteUserById method for id={}", id);
        try {
            String message = userService.deleteUserById(id);
            return ResponseEntity.ok(message);
        } catch (UserNotFoundException e) {
            log.warn("User not found for delete by id={}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Unexpected error in deleteUserById for id={}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/name")
    public ResponseEntity<String> deleteUserByName(@RequestParam String userName) {
        log.info("Inside the deleteUserByName method for userName={}", userName);
        try {
            String message = userService.deleteUserByName(userName);
            return ResponseEntity.ok(message);
        } catch (UserNotFoundException e) {
            log.warn("User not found for delete by name={}: {}", userName, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Unexpected error in deleteUserByName for userName={}", userName, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    public ResponseEntity<Integer> saveUser(@RequestBody UserRequest userRequest) {
        log.info("Inside the UserController.saveUser method, userRequest={}", userRequest);
        try {
            int userId = userService.save(userRequest);
            log.info("User data is saved successfully: {}", userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(userId);
        } catch (Exception e) {
            log.error("Exception occurred while saving user", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Integer> updateUser(@PathVariable("id") int userId,
                                              @RequestBody UserUpdateRequest userUpdateRequest) throws UserNotFoundException {
        log.info("Inside the UserController.updateUser method, userId={}, request={}", userId, userUpdateRequest);
        int updatedUserId = userService.update(userId, userUpdateRequest);
        log.info("User data is updated successfully for id: {}", updatedUserId);
        return ResponseEntity.ok(updatedUserId);
    }

    @GetMapping("/byDates")
    public ResponseEntity<List<UserTO>> getUsersByDateRange(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("Inside getUsersByDateRange from {} to {}", startDate, endDate);
        try {
            List<UserTO> users = userService.findUsersByBetwen(startDate, endDate);
            return ResponseEntity.ok(users);
        } catch (UserNotFoundException e) {
            log.warn("No users found in date range {} to {}: {}", startDate, endDate, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Unexpected error in getUsersByDateRange", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/message")
    public ResponseEntity<List<UserTO>> getUserMessages() {
        log.info("Inside the getUserMessages method");
        try {
            List<UserTO> users = userService.findAllUsers();
            if (users == null || users.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
            }
            for (UserTO user : users) {
                messageProducer.sendMessage(user);
            }
            return ResponseEntity.ok().build();
        } catch (UserNotFoundException e) {
            log.warn("No users found for getUserMessages: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            log.error("Unexpected error in getUserMessages", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}