package com.university.knowledge.service;

import com.university.knowledge.controller.AdminUserController;
import com.university.knowledge.dto.UserResponse;
import com.university.knowledge.entity.User;
import com.university.knowledge.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserControllerTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AdminUserController adminUserController;

    @Test
    void returnsUserDetailsWithoutPasswordHashes() {
        User student = new User(
                "student_test",
                "hashed-password-one",
                "STUDENT"
        );

        User faculty = new User(
                "faculty_test",
                "hashed-password-two",
                "FACULTY"
        );

        when(userRepository.findAll())
                .thenReturn(List.of(student, faculty));

        List<UserResponse> users = adminUserController.getAllUsers();

        assertEquals(2, users.size());
        assertEquals("student_test", users.get(0).username());
        assertEquals("STUDENT", users.get(0).role());
        assertEquals("faculty_test", users.get(1).username());
        assertEquals("FACULTY", users.get(1).role());
    }

    @Test
    void returnsEmptyListWhenNoUsersExist() {
        when(userRepository.findAll()).thenReturn(List.of());

        List<UserResponse> users = adminUserController.getAllUsers();

        assertEquals(0, users.size());
    }
}
