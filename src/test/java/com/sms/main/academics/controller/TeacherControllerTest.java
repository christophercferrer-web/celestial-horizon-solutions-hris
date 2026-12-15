package com.sms.main.academics.controller;

import com.sms.main.academics.dto.TeacherWithUserDTO;
import com.sms.main.academics.entity.Teacher;
import com.sms.main.academics.service.TeacherService;
import com.sms.main.governance.entity.User;
import com.sms.main.people.entity.PersonnelStatus;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TeacherController.class)
@AutoConfigureMockMvc(addFilters = false)
class TeacherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TeacherService teacherService;

    @Test
    void testCreateTeacher() throws Exception {
        Teacher teacher = new Teacher();
        teacher.setId(1L);
        teacher.setEmployeeNumber("EMP001");

        when(teacherService.saveTeacher(Mockito.any(Teacher.class))).thenReturn(teacher);

        mockMvc.perform(post("/api/teachers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"employeeNumber\":\"EMP001\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeNumber").value("EMP001"));
    }

    @Test
    void testAddTeacherByEmailSuccess() throws Exception {
        Teacher teacher = new Teacher();
        teacher.setId(2L);
        teacher.setEmployeeNumber("EMP002");

        Teacher teacherDetails = new Teacher();
        teacherDetails.setEmployeeNumber("EMP002");

        when(teacherService.addTeacherIfVerified(eq("test@example.com"), Mockito.any(Teacher.class)))
                .thenReturn(Optional.of(teacher));

        mockMvc.perform(post("/api/teachers/by-email?email=test@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"employeeNumber\":\"EMP002\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2));
    }

    @Test
    void testGetTeacherIdByUserIdFound() throws Exception {
        Teacher teacher = new Teacher();
        teacher.setId(3L);

        when(teacherService.getTeacherByUserId(10L)).thenReturn(Optional.of(teacher));

        mockMvc.perform(get("/api/teachers/by-user/10"))
                .andExpect(status().isOk())
                .andExpect(content().string("3"));
    }

    @Test
    void testGetAllTeachers() throws Exception {
        Teacher teacher = new Teacher();
        teacher.setId(4L);
        teacher.setEmployeeNumber("EMP004");
        teacher.setStatus(PersonnelStatus.ACTIVE);

        User user = new User();
        user.setEmail("teacher@example.com");
        user.setFirstName("Teacher");
        user.setLastName("Example");
        user.setGender("FEMALE");

        TeacherWithUserDTO dto = new TeacherWithUserDTO(teacher, user);
        when(teacherService.getAllTeachersWithUser(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(dto), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/teachers?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].employeeNumber").value("EMP004"));
    }

    @Test
    void testUpdateTeacher() throws Exception {
        Teacher teacher = new Teacher();
        teacher.setId(5L);
        teacher.setEmployeeNumber("EMP005");

        when(teacherService.saveTeacher(Mockito.any(Teacher.class))).thenReturn(teacher);

        mockMvc.perform(put("/api/teachers/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"employeeNumber\":\"EMP005\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5));
    }
}
