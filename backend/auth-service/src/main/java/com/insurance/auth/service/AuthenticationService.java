
package com.insurance.auth.service;

import com.insurance.auth.entity.User;
import com.insurance.auth.jwt.JwtUtil;
import com.insurance.auth.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AuthenticationService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthenticationService(
            UserRepository userRepository,
            JwtUtil jwtUtil) {

        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.jwtUtil = jwtUtil;
    }

    // Register User
    public User registerUser(
            String name,
            String email,
            String password,
            String role) {

        if (userRepository.existsByEmail(email)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        String assignedRole = "POLICYHOLDER".equalsIgnoreCase(
                role == null ? "" : role.trim()) ? "POLICYHOLDER" : "USER";

        User user = new User(
                name,
                email,
                passwordEncoder.encode(password),
                assignedRole
        );

        return userRepository.save(user);
    }

    // Login User
    @Transactional(readOnly = true)
    public String loginUser(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        return jwtUtil.generateToken(
                user.getEmail(),
                user.getRole()
        );
    }

    // Get All Users
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Get User by ID
    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // Update User
    public Optional<User> updateUser(Long id, User updatedUser) {

        return userRepository.findById(id)
                .map(existingUser -> {

                    if (!existingUser.getEmail().equalsIgnoreCase(
                            updatedUser.getEmail())
                            && userRepository.existsByEmail(
                                    updatedUser.getEmail())) {

                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Email already registered"
                        );
                    }

                    existingUser.setName(updatedUser.getName());
                    existingUser.setEmail(updatedUser.getEmail());
                    existingUser.setRole(updatedUser.getRole());

                    // Encode the new password if supplied
                    if (updatedUser.getPassword() != null
                            && !updatedUser.getPassword().isBlank()) {

                        existingUser.setPassword(
                                passwordEncoder.encode(
                                        updatedUser.getPassword()));
                    }

                    return userRepository.save(existingUser);
                });
    }

    // Delete User
    public boolean deleteUser(Long id) {

        Optional<User> user = userRepository.findById(id);

        if (user.isPresent()) {
            userRepository.delete(user.get());
            return true;
        }

        return false;
    }
}
