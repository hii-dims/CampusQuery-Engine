package com.university.knowledge.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.knowledge.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registrationShouldCreateStudentWithoutExposingPassword()
            throws Exception {

        String username = uniqueUsername();

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AuthRequest(username, "DemoPass123!")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andReturn();

        var user = userRepository.findByUsername(username)
                .orElseThrow();

        org.junit.jupiter.api.Assertions.assertTrue(
                passwordEncoder.matches("DemoPass123!", user.getPassword())
        );

        org.junit.jupiter.api.Assertions.assertFalse(
                result.getResponse().getContentAsString()
                        .contains("DemoPass123!")
        );
    }

    @Test
    void validLoginShouldCreateAuthenticatedSession()
            throws Exception {

        String username = uniqueUsername();
        String password = "DemoPass123!";

        registerUser(username, password);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AuthRequest(username, password)
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andReturn();

        org.junit.jupiter.api.Assertions.assertNotNull(
                result.getRequest().getSession(false),
                "Successful login should create a session"
        );
    }

    @Test
    void loginShouldRejectIncorrectPassword()
            throws Exception {

        String username = uniqueUsername();

        registerUser(username, "CorrectPass123!");

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AuthRequest(username, "WrongPass123!")
                        )))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registrationShouldRejectInvalidUsername()
            throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AuthRequest("ab", "DemoPass123!")
                        )))
                .andExpect(status().isBadRequest());
    }

    private void registerUser(String username, String password)
            throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AuthRequest(username, password)
                        )))
                .andExpect(status().isOk());
    }

    private String uniqueUsername() {
        return "test_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12);
    }

    private record AuthRequest(String username, String password) {
    }
}
