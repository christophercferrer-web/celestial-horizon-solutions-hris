package com.sms.main.governance.service;

import com.sms.main.governance.entity.Roles;
import com.sms.main.governance.entity.User;
import com.sms.main.governance.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private UserRepository userRepository;
    private UserService userService;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        userService = new UserService(userRepository, passwordEncoder);
    }

    @Test
    void testGetAllUsers() {
        User user = new User();
        user.setFirstName("John");
        user.setLastName("Doe");
        when(userRepository.findAllNotDeleted()).thenReturn(List.of(user));

        List<User> users = userService.getAllUsers();
        assertEquals(1, users.size());
        assertEquals("John", users.get(0).getFirstName());
        assertEquals("Doe", users.get(0).getLastName());
    }

    @Test
    void testGetUserById() {
        User user = new User();
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        Optional<User> result = userService.getUserById(1L);
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    void testCreateUser() {
        User user = new User();
        user.setFirstName("Jane");
        user.setLastName("Doe");
        user.setPassword("plain-text-password");
        when(userRepository.save(user)).thenReturn(user);

        User saved = userService.createUser(user);
        assertEquals("Jane", saved.getFirstName());
        assertEquals("Doe", saved.getLastName());
        assertTrue(passwordEncoder.matches("plain-text-password", saved.getPassword()));
        assertNotEquals("plain-text-password", saved.getPassword());
    }

    @Test
    void testUpdateUser() {
        User existing = new User();
        existing.setId(1L);
        existing.setFirstName("Old");
        existing.setLastName("Name");
        existing.setRole(Roles.STUDENT);
        existing.setIsEmployee(false);
        existing.setStatus("ACTIVE");
        existing.setEmployeeNumber("OLD-001");

        User updated = new User();
        updated.setFirstName("New");
        updated.setLastName("Name");
        updated.setRole(Roles.ADMIN);
        updated.setIsEmployee(true);
        updated.setStatus("INACTIVE");
        updated.setEmployeeNumber("EMP-123");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenReturn(existing);

        Optional<User> result = userService.updateUser(1L, updated);

        assertTrue(result.isPresent());
        assertEquals("New", result.get().getFirstName());
        assertEquals("Name", result.get().getLastName());
        assertEquals(Roles.ADMIN, result.get().getRole());
        assertTrue(Boolean.TRUE.equals(result.get().getIsEmployee()));
        assertEquals("INACTIVE", result.get().getStatus());
        assertEquals("EMP-123", result.get().getEmployeeNumber());
    }

    @Test
    void testDeleteUser() {
        User existing = new User();
        existing.setId(1L);
        existing.setStatus("ACTIVE");
        existing.setVerified(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenReturn(existing);

        boolean deleted = userService.deleteUser(1L);
        assertTrue(deleted);
        assertEquals("DELETED", existing.getStatus());
        assertFalse(existing.isVerified());
        assertNotNull(existing.getUpdatedDate());
        verify(userRepository).save(existing);
        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void testDeletedUserCannotBeRetrievedUpdatedOrDeletedAgain() {
        User deleted = new User();
        deleted.setId(1L);
        deleted.setStatus("DELETED");
        when(userRepository.findById(1L)).thenReturn(Optional.of(deleted));

        assertTrue(userService.getUserById(1L).isEmpty());
        assertTrue(userService.updateUser(1L, new User()).isEmpty());
        assertFalse(userService.deleteUser(1L));
        verify(userRepository, never()).save(any(User.class));
        verify(userRepository, never()).delete(any(User.class));
    }

}