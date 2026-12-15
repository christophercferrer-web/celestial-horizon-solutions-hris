package com.sms.main.governance.controller;

import com.sms.main.governance.entity.Roles;
import com.sms.main.governance.entity.User;
import com.sms.main.governance.service.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Test
    void testGetAllUsers() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setFirstName("John");
        user.setLastName("Doe");

        Page<User> userPage = new PageImpl<>(List.of(user), PageRequest.of(0, 10), 1);

        when(userService.getAllUsers(any(Pageable.class)))
            .thenReturn(userPage);

        mockMvc.perform(get("/api/users/getAll?page=0&size=10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].firstName").value("John"));
    }

    @Test
    void testGetUserById() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setFirstName("Jane");
        user.setLastName("Doe");

        when(userService.getUserById(1L)).thenReturn(Optional.of(user));

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Doe"));
    }

    @Test
    void testCreateUser() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setFirstName("New");
        user.setLastName("User");
        user.setRole(Roles.STUDENT);
        user.setPassword("$2a$12$stored-hash");

        when(userService.createUser(Mockito.any(User.class))).thenReturn(user);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"firstName\":\"New\",\"lastName\":\"User\",\"role\":\"STUDENT\",\"password\":\"plain-text-password\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("User"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void testUpdateUser() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setFirstName("Updated");
        user.setLastName("User");
        user.setIsEmployee(true);
        user.setStatus("INACTIVE");
        user.setEmployeeNumber("EMP-123");

        when(userService.updateUser(eq(1L), Mockito.any(User.class))).thenReturn(Optional.of(user));

        mockMvc.perform(put("/api/users/1")
                .contentType(MediaType.APPLICATION_JSON)
            .content("{\"firstName\":\"Updated\",\"lastName\":\"User\",\"isEmployee\":true,\"status\":\"INACTIVE\",\"employeeNumber\":\"EMP-123\"}"))
                .andExpect(status().isOk())
            .andExpect(jsonPath("$.lastName").value("User"))
            .andExpect(jsonPath("$.isEmployee").value(true))
            .andExpect(jsonPath("$.status").value("INACTIVE"))
            .andExpect(jsonPath("$.employeeNumber").value("EMP-123"));
    }

    @Test
    void testDeleteUser() throws Exception {
        when(userService.deleteUser(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testGetUserByIdNotFound() throws Exception {
        when(userService.getUserById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateUserNotFound() throws Exception {
        when(userService.updateUser(eq(5L), Mockito.any(User.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/users/5")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"firstName\":\"No\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteUserNotFound() throws Exception {
        when(userService.deleteUser(2L)).thenReturn(false);

        mockMvc.perform(delete("/api/users/2"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetAllUsers_withEmailOrNameFilter() throws Exception {
        User u = new User();
        u.setId(10L);
        u.setEmail("match@domain.com");

        when(userService.searchUsers(eq("match"), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(u), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/users/getAll").param("email", "match"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value("match@domain.com"));

            verify(userService).searchUsers(eq("match"), any(PageRequest.class));
    }

}