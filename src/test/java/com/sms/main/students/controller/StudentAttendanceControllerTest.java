package com.sms.main.students.controller;

import com.sms.main.academics.entity.Level;
import com.sms.main.shared.entity.Section;
import com.sms.main.students.entity.Student;
import com.sms.main.students.entity.StudentAttendance;
import com.sms.main.students.repository.StudentRepository;
import com.sms.main.students.service.StudentAttendanceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentAttendanceController.class)
@AutoConfigureMockMvc(addFilters = false)
public class StudentAttendanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private StudentAttendanceService service;

    @MockBean
    private StudentRepository studentRepository;

    @Test
    public void createAttendanceWithStudentInfo_shouldPopulateAndSave() throws Exception {
        StudentAttendance input = new StudentAttendance();
        input.setStudentNumber("S-1");
        input.setD1("P");

        Student student = new Student();
        student.setStudentNumber("S-1");
        student.setFirstName("Jane");
        student.setLastName("Doe");
        student.setGender("Female");

        StudentAttendance saved = new StudentAttendance();
        saved.setId(100L);
        saved.setStudentNumber("S-1");
        saved.setStudentName("Doe, Jane");
        saved.setGender("Female");
        saved.setD1("P");

        when(studentRepository.findByStudentNumber("S-1")).thenReturn(Optional.of(student));
        when(service.saveAttendance(any(StudentAttendance.class))).thenReturn(saved);

        mockMvc.perform(post("/api/attendance")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.studentName").value("Doe, Jane"))
                .andExpect(jsonPath("$.gender").value("Female"));

        verify(service).saveAttendance(any(StudentAttendance.class));
    }

    @Test
    public void createAttendance_studentNotFound_shouldReturn500() throws Exception {
        StudentAttendance input = new StudentAttendance();
        input.setStudentNumber("UNKNOWN");

        when(studentRepository.findByStudentNumber("UNKNOWN")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/attendance")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isInternalServerError());

        verifyNoInteractions(service);
    }

    @Test
    public void getAllAttendance_noRole_shouldReturn500() throws Exception {
        mockMvc.perform(get("/api/attendance"))
                .andExpect(status().isInternalServerError());

        verifyNoInteractions(service);
    }

    @Test
    public void getAllAttendance_asAdmin_shouldReturnPage() throws Exception {
        StudentAttendance a = new StudentAttendance();
        a.setId(1L);
        a.setStudentNumber("S-A1");

        when(service.getAllAttendance(any(PageRequest.class), eq((String) null))).thenReturn(new PageImpl<>(List.of(a)));

        mockMvc.perform(get("/api/attendance").sessionAttr("role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].studentNumber").value("S-A1"));

        verify(service).getAllAttendance(any(PageRequest.class), eq((String) null));
    }

    @Test
    public void getAllAttendance_asTeacher_shouldUseFilters() throws Exception {
        StudentAttendance a = new StudentAttendance();
        a.setId(2L);
        a.setStudentNumber("S-T1");

        when(service.getAttendanceByTeacherAndFilters(eq(5L), eq(Level.GRADE_1), eq(Section.RAINBOW), eq((String) null), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(a)));

        mockMvc.perform(get("/api/attendance")
                .param("teacherId", "5")
                .param("level", "GRADE_1")
                .param("section", "RAINBOW")
                .sessionAttr("role", "TEACHER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].studentNumber").value("S-T1"));

        verify(service).getAttendanceByTeacherAndFilters(eq(5L), eq(Level.GRADE_1), eq(Section.RAINBOW), eq((String) null), any(PageRequest.class));
    }

    @Test
    public void getAttendanceByStudentNumber_shouldReturnPage() throws Exception {
        StudentAttendance a = new StudentAttendance();
        a.setId(3L);
        a.setStudentNumber("S-3");

        // No schoolYear param supplied, so the controller forwards a null year and
        // the service falls back to the unfiltered lookup.
        when(service.getAttendanceByStudentNumberAndSchoolYear(eq("S-3"), isNull(), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(a)));

        mockMvc.perform(get("/api/attendance/student")
                .param("studentNumber", "S-3")
                .sessionAttr("role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].studentNumber").value("S-3"));

        verify(service).getAttendanceByStudentNumberAndSchoolYear(eq("S-3"), isNull(), any(PageRequest.class));
    }

    @Test
    public void getAttendanceByStudentNumber_withSchoolYear_scopesToThatYear() throws Exception {
        StudentAttendance a = new StudentAttendance();
        a.setId(4L);
        a.setStudentNumber("S-4");
        a.setSchoolYear("2027-2028");

        when(service.getAttendanceByStudentNumberAndSchoolYear(eq("S-4"), eq("2027-2028"), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(a)));

        mockMvc.perform(get("/api/attendance/student")
                .param("studentNumber", "S-4")
                .param("schoolYear", "2027-2028")
                .sessionAttr("role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].schoolYear").value("2027-2028"));

        verify(service).getAttendanceByStudentNumberAndSchoolYear(eq("S-4"), eq("2027-2028"), any(PageRequest.class));
    }

    @Test
    public void getAttendanceById_shouldReturnEntity() throws Exception {
        StudentAttendance a = new StudentAttendance();
        a.setId(11L);
        a.setStudentNumber("S-11");

        when(service.getAttendanceById(11L)).thenReturn(a);

        mockMvc.perform(get("/api/attendance/11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentNumber").value("S-11"));

        verify(service).getAttendanceById(11L);
    }

    @Test
    public void updateAttendance_shouldPartiallyUpdateAndSave() throws Exception {
        StudentAttendance existing = new StudentAttendance();
        existing.setId(50L);
        existing.setD1("P");
        existing.setD2("P");

        StudentAttendance updatedReq = new StudentAttendance();
        updatedReq.setD1("A"); // change day 1 to Absent

        StudentAttendance saved = new StudentAttendance();
        saved.setId(50L);
        saved.setD1("A");
        saved.setD2("P");

        when(service.getAttendanceById(50L)).thenReturn(existing);
        when(service.saveAttendance(any(StudentAttendance.class))).thenReturn(saved);

        mockMvc.perform(put("/api/attendance/50")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(50))
                .andExpect(jsonPath("$.d1").value("A"))
                .andExpect(jsonPath("$.d2").value("P"));

        verify(service).getAttendanceById(50L);
        verify(service).saveAttendance(any(StudentAttendance.class));
    }

    @Test
    public void deleteAttendance_shouldInvokeService() throws Exception {
        doNothing().when(service).deleteAttendance(77L);

        mockMvc.perform(delete("/api/attendance/77"))
                .andExpect(status().isOk());

        verify(service).deleteAttendance(77L);
    }
}
