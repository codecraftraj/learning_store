package com.selflearning.store.controller;

import com.selflearning.store.dtos.ChangeUserPassword;
import com.selflearning.store.dtos.RegisterNewUser;
import com.selflearning.store.dtos.UpdateUserDetails;
import com.selflearning.store.dtos.UserDto;
import com.selflearning.store.exceptions.UnauthorizedUser;
import com.selflearning.store.exceptions.UserExistWithSameEmail;
import com.selflearning.store.exceptions.UserNotFound;
import com.selflearning.store.mapping.UserMapper;
import com.selflearning.store.repositories.UserRepository;
import com.selflearning.store.services.UserServices;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@RestController
@AllArgsConstructor
@RequestMapping("/users")
public class UserController {

    // Injecting dependencies using constructor injection
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserServices userServices;

    // ===================== GET ALL USERS =====================
    @GetMapping
    public Iterable<UserDto> getAllUser(
            @RequestParam(required = false, defaultValue = "") String sort
    ){
        return userServices.getAllUser(sort);
    }

    // ===================== GET USER BY ID =====================
    @GetMapping("/{Id}")
    public UserDto getUserById(@PathVariable("Id") Long id){
        return userServices.getUserById(id);
    }

    // ===================== REGISTER NEW USER =====================
    @PostMapping
    public ResponseEntity<?> RegisterUsers(
            @Valid @RequestBody RegisterNewUser request,
            UriComponentsBuilder uriBuilder
    ){
        var newUser = userServices.registerUsers(request);
        var uri = uriBuilder.path("/users/{id}").buildAndExpand(newUser.getId()).toUri();
        return ResponseEntity.created(uri).body(newUser);
    }

    // ===================== UPDATE USER Details =====================
    @PostMapping({"/{id}"})
    public ResponseEntity<?> UpdateUsers(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserDetails request
    ){
        var updatedUser = userServices.updateUserDetails(request, id);
        return ResponseEntity.ok(updatedUser);
    }

    // ===================== UPDATE USER Password =====================
    @PostMapping({"/{id}/change-password"})
    public ResponseEntity<?> ChangePassword(
            @PathVariable Long id,
            @RequestBody ChangeUserPassword request){
        userServices.changePassword(request, id);
        return ResponseEntity.noContent().build();
    }

    // ===================== Delete USER From Database =====================
    @DeleteMapping({"/{id}"})
    public ResponseEntity<?> DeleteUser(@PathVariable Long id){
        userServices.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // ===================== Global Exception Handling ================================

    // ===================== User Exist With Same Email Exception =====================
    @ExceptionHandler(UserExistWithSameEmail.class)
    public ResponseEntity<Map<String,String>> handleUserExistWithSameEmail(UserExistWithSameEmail e){
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message","User already exist with the same email, user another email id"));
    }

    // ===================== User Not Exist With ID =====================
    @ExceptionHandler(UserNotFound.class)
    public ResponseEntity<Map<String,String>> userNotFound(){
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message","User not found with the given id"));
    }

    // ===================== User Not Exist With ID =====================
    @ExceptionHandler(UnauthorizedUser.class)
    public ResponseEntity<Map<String,String>> unauthorizedUser(){
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message","Incorrect credentials"));
    }


}
