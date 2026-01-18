package com.example.blog_management.service;

import com.example.blog_management.model.User;
import com.example.blog_management.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import com.example.blog_management.exception.ResourceNotFoundException;
import com.example.blog_management.dto.CreateUserRequest;
import com.example.blog_management.dto.UserResponse;

import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection (best practice)
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private UserResponse mapToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }

    public UserResponse createUser(CreateUserRequest request) {

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        if (request.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        User savedUser = userRepository.save(user);

        return mapToResponse(savedUser);
    }


    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public UserResponse getUserById(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        return mapToResponse(user);
    }

    public UserResponse updateUser(String userId, CreateUserRequest request) {
    User existingUser = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

    existingUser.setName(request.getName());
    existingUser.setEmail(request.getEmail());

    if (request.getPassword() != null) {
            existingUser.setPassword(
                    passwordEncoder.encode(request.getPassword())
            );
        }

    User savedUser = userRepository.save(existingUser);
    return mapToResponse(savedUser);
}

    public void deleteUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );
        userRepository.delete(user);
    }

}
