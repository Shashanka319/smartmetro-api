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
    @GetMapping                                 //Read the Data Source
    public ResponseEntity<List<UserTO>> getAllUsers() {
        log.info("Inside the getAllUsers method");
        List<UserTO> userTo=null;
        try{
            userTo=userService.findAllUsers();
        }
        catch (UserNotFoundException e){
            log.error("User not found");
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);//400 error
        }
        catch (Exception e){
            log.error("Exception Occured Check Once");
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);//500 error
        }
        return new ResponseEntity<>( userTo,HttpStatus.OK);
    }
    @GetMapping("/{id}")
    public ResponseEntity<UserTO> getUserById(@PathVariable Integer id) {
        log.info("Inside the getUserById method");
        UserTO userTO=null;
        try {
            userTO=userService.findUserByID(id);
        }catch (UserNotFoundException e){
            log.error("User not found");
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        catch (Exception e){
            log.error("Exception Occured Check Once");
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>(userTO,HttpStatus.OK);
    }

    @GetMapping("/userName")
    public ResponseEntity<List<UserTO>> getUserByName(@RequestParam String userName) {
        log.info("Inside the getUserByName method");
        List<UserTO> userTO=null;
        try {
            userTO=userService.findUserByName(userName);
        }catch (UserNotFoundException e){
            log.error("User not found");
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        catch (Exception e){
            log.error("Exception Occured Check Once");
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>(userTO,HttpStatus.OK);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity <String>deleteUserById(@PathVariable Integer id) {
        log.info("Inside the deleteUserById method");
        String userName=null;
        try{
            userName=userService.deleteUserById(id);
        }catch (UserNotFoundException e){
            log.error("User not found");
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        catch (Exception e){
            log.error("Exception Occured Check Once");
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>(userName,HttpStatus.OK);
    }
    @DeleteMapping("/name")
    public ResponseEntity<String> deleteUserByName(@RequestParam String userName) {
        log.info("Inside the deleteUserByName method");
        String name=null;
        try{
            name=userService.deleteUserByName(userName);
        }catch (UserNotFoundException e){
            log.error("User not found");
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        catch (Exception e){
            log.error("Exception Occured Check Once");
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>(name,HttpStatus.OK);
    }
    @PostMapping
    public ResponseEntity<Integer> saveUser(@RequestBody UserRequest userRequest) {
        log.info("Inside the User Controller.saveUser method, UserTO:{}", userRequest);
        try {
            int userID = userService.save(userRequest);
            log.info("User Data is saved successfully: {}", userID);
            return ResponseEntity.status(HttpStatus.CREATED).body(userID);
        } catch (Exception e) {
            log.error("Exception occurred while saving user", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PutMapping("/{id}")
    public ResponseEntity<Integer> updateUser(@PathVariable("id") int userId,
                                              @RequestBody UserUpdateRequest userUpdateRequest) throws UserNotFoundException {
        log.info("Inside the UserController.updateUser method, userId:{}, UserTO:{}", userId, userUpdateRequest);

        int updatedUserId = userService.update(userId, userUpdateRequest);
        log.info("User data is updated successfully for id: {}", updatedUserId);

        return ResponseEntity.status(HttpStatus.OK).body(updatedUserId);
    }

    @GetMapping("/byDates")
    public ResponseEntity<List<UserTO>> getUsersByDateRange(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) throws UserNotFoundException {

        List<UserTO> users = null;
        try{
            users =userService.findUsersByBetwen(startDate, endDate);
        } catch (UserNotFoundException e){
            log.error("User not found");
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);//400 error
        }
        catch (Exception e){
            log.error("Exception Occured Check Once");
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);//500 error
        }
        return new ResponseEntity<>(users,HttpStatus.OK);
    }

    @GetMapping("/message")
    public ResponseEntity<List<UserTO>> getUserMessages() {
        log.info("Inside the getUserMessages method");
        List<UserTO> userTO=null;
        try{
            userTO = userService.findAllUsers();
            if(userTO==null || userTO.isEmpty()){
                return new ResponseEntity<List<UserTO>>(HttpStatus.NO_CONTENT);
            }
            for(UserTO userTo : userTO){
                messageProducer.sendMessage(userTo);
            }
            return new ResponseEntity<List<UserTO>>(HttpStatus.OK);
        }
        catch (UserNotFoundException e){
            log.error("User not found");
            return new ResponseEntity<List<UserTO>>(HttpStatus.NOT_FOUND);
        }
        catch (Exception e){
            log.error("Exception Occured Check Once");
            return new ResponseEntity<List<UserTO>>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }





}
