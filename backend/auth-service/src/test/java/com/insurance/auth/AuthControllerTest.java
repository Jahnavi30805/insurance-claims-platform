
package com.insurance.auth;

import com.insurance.auth.controller.AuthController;
import com.insurance.auth.service.AuthenticationService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthenticationService authenticationService;
    
    @MockitoBean
    private com.insurance.auth.jwt.JwtUtil jwtUtil;

    @Test
    void testUserRegistration() throws Exception {

    	when(authenticationService.registerUser(
    	        "Test User",
    	        "test@gmail.com",
    	        "Test@123",
    	        "USER"
    	)).thenReturn(null);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Test User",
                        "email": "test@gmail.com",
                        "password": "Test@123",
                        "role": "USER"
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(content().string("User registered successfully"));
    }

    @Test
    void testUserLogin() throws Exception {

        when(authenticationService.loginUser(
                "test@gmail.com",
                "Test@123"
        )).thenReturn("mock-jwt-token");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "email": "test@gmail.com",
                        "password": "Test@123"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(content().string("mock-jwt-token"));
    }

}
