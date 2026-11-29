
package com.insurance.auth;

import com.insurance.auth.entity.User;
import com.insurance.auth.jwt.JwtUtil;
import com.insurance.auth.repository.UserRepository;
import com.insurance.auth.service.AuthenticationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthenticationService authenticationService;

    private BCryptPasswordEncoder encoder;

    @BeforeEach
    void setUp() {
        encoder = new BCryptPasswordEncoder();
    }

    @Test
    void testSuccessfulRegistration() {

        when(userRepository.existsByEmail("test@gmail.com"))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User user = authenticationService.registerUser(
                "Test User",
                "test@gmail.com",
                "Test@123",
                "USER"
        );

        assertEquals("test@gmail.com", user.getEmail());
        assertEquals("USER", user.getRole());
        assertTrue(encoder.matches("Test@123", user.getPassword()));

        verify(userRepository).save(any(User.class));
    }

    @Test
    void policyholderRegistrationKeepsPolicyholderRole() {
        when(userRepository.existsByEmail("policyholder@gmail.com"))
                .thenReturn(false);
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User user = authenticationService.registerUser(
                "Policyholder",
                "policyholder@gmail.com",
                "Test@123",
                " policyholder "
        );

        assertEquals("POLICYHOLDER", user.getRole());
    }

    @Test
    void publicRegistrationCannotAssignPrivilegedRoles() {
        when(userRepository.existsByEmail("admin@gmail.com"))
                .thenReturn(false);
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User user = authenticationService.registerUser(
                "Requested Admin",
                "admin@gmail.com",
                "Test@123",
                "ADMIN"
        );

        assertEquals("USER", user.getRole());
    }

    @Test
    void testDuplicateEmailRegistration() {

        when(userRepository.existsByEmail("test@gmail.com"))
                .thenReturn(true);

        assertThrows(
                ResponseStatusException.class,
                () -> authenticationService.registerUser(
                        "Test User",
                        "test@gmail.com",
                        "Test@123",
                        "USER"
                )
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testSuccessfulLogin() {

        User user = new User(
                "Test User",
                "test@gmail.com",
                encoder.encode("Test@123"),
                "USER"
        );

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        when(jwtUtil.generateToken("test@gmail.com", "USER"))
                .thenReturn("mock-jwt-token");

        String token = authenticationService.loginUser(
                "test@gmail.com",
                "Test@123"
        );

        assertEquals("mock-jwt-token", token);

        verify(jwtUtil).generateToken("test@gmail.com", "USER");
    }

    @Test
    void testLoginWithWrongPassword() {

        User user = new User(
                "Test User",
                "test@gmail.com",
                encoder.encode("Correct@123"),
                "USER"
        );

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        assertThrows(
                RuntimeException.class,
                () -> authenticationService.loginUser(
                        "test@gmail.com",
                        "Wrong@123"
                )
        );

        verify(jwtUtil, never()).generateToken(anyString(), anyString());
    }
}
