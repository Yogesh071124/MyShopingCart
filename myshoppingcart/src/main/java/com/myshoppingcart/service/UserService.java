
package com.myshoppingcart.service;

import com.myshoppingcart.dto.UserRegistrationRequest;
import com.myshoppingcart.dto.UserResponse;
import com.myshoppingcart.entity.User;
import com.myshoppingcart.mapper.UserMapper;
import com.myshoppingcart.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    // Register new user
    public UserResponse registerUser(UserRegistrationRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        User user = new User();

        user.setRole("CUSTOMER");
        user.setActive(true);
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setMobileNumber(request.getMobileNumber());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);

        return userMapper.toUserResponse(savedUser);
    }

    // Login user
    public UserResponse loginUser(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password"));

        if (!user.getActive()) {
            throw new RuntimeException("Your account is inactive");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        return userMapper.toUserResponse(user);
    }

    // Get user by email
    public Optional<UserResponse> getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .map(userMapper::toUserResponse);
    }

    // Get user by ID
    public Optional<UserResponse> getUserById(Long id) {

        return userRepository.findById(id)
                .map(userMapper::toUserResponse);
    }
}
