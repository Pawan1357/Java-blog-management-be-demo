package com.example.blog_management.controller;

import com.example.blog_management.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.example.blog_management.dto.CreateUserRequest;
import com.example.blog_management.dto.UserResponse;
import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // CREATE user
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping
    public UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }


    // GET all users
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    // GET user by ID
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable String id) {
        return userService.getUserById(id);
    }

    // UPDATE user
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public UserResponse updateUser(@PathVariable String id, @RequestBody CreateUserRequest user) {
        return userService.updateUser(id, user);
    }
    
    // DELETE user
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable String id) {
        userService.deleteUser(id);
    }

}
