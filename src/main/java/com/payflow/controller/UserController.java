package com.payflow.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.payflow.entity.User;
import com.payflow.service.UserService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
@Validated
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User createUser(@Valid @RequestBody User user) {
        System.out.println("POST /users with @RequestBody: " + user);
        return userService.registerUser(user);
    }

    @PostMapping("/without-request-body")
    public User createUserWithoutRequestBody(User user) {
        System.out.println("POST /users/without-request-body without @RequestBody: " + user);
        return user;
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public Optional<User> getUserById(@PathVariable @Positive(message = "User ID must be positive") Long id) {
        return userService.getUserById(id);
    }

    @GetMapping("/upi/{upiId}")
    public Optional<User> getByUpi(@PathVariable String upiId) {
        return userService.findByUpiId(upiId);
    }

    @GetMapping("/balance-above/{amount}")
    public List<User> getUsersWithBalanceAbove(@PathVariable Double amount) {
        return userService.findUsersWithBalanceAbove(amount);
    }
}
