package com.sms.main.academics.controller;

import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.QuarterlyRemarks;
import com.sms.main.academics.service.QuarterlyRemarksService;
import com.sms.main.shared.entity.Section;
import com.sms.main.students.entity.Student;
import com.sms.main.students.repository.StudentRepository;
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

@WebMvcTest(QuarterlyRemarksController.class)
@AutoConfigureMockMvc(addFilters = false)
public class QuarterlyRemarksControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private QuarterlyRemarksService service;

    @MockBean
    private StudentRepository studentRepository;

    @Test
    public void getRemarksById_shouldReturnRemarks() throws Exception {
        QuarterlyRemarks r = new QuarterlyRemarks();
        r.setId(10L);
        r.setStudentNumber("SN10");
        r.setStudentName("Doe, John");

        when(service.getRemarksById(10L)).thenReturn(Optional.of(r));

        mockMvc.perform(get("/api/remarks/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentNumber").value("SN10"))
                .andExpect(jsonPath("$.studentName").value("Doe, John"));

        verify(service).getRemarksById(10L);
    }

    @Test
    public void getRemarksById_notFound_shouldReturn500() throws Exception {
        when(service.getRemarksById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/remarks/99"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    public void getAllRemarks_noRole_shouldReturn500() throws Exception {
        mockMvc.perform(get("/api/remarks"))
                .andExpect(status().isInternalServerError());

        verifyNoInteractions(service);
    }

    @Test
    public void getAllRemarks_asAdmin_shouldReturnPage() throws Exception {
        QuarterlyRemarks r = new QuarterlyRemarks();
        r.setId(3L);
        r.setStudentNumber("S-3");

        when(service.getAllRemarks(any(PageRequest.class))).thenReturn(new PageImpl<>(List.of(r)));

        mockMvc.perform(get("/api/remarks").sessionAttr("role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].studentNumber").value("S-3"));

        verify(service).getAllRemarks(any(PageRequest.class));
    }

    @Test
    public void getAllRemarks_asTeacher_shouldDelegateToService() throws Exception {
        QuarterlyRemarks r = new QuarterlyRemarks();
        r.setId(4L);
        r.setStudentNumber("S-4");

        when(service.getRemarksByTeacherAndSection(eq(7L), eq(Level.GRADE_1), eq(Section.RAINBOW), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(r)));

        mockMvc.perform(get("/api/remarks")
                .param("teacherId", "7")
                .param("level", "GRADE_1")
                .param("section", "RAINBOW")
                .sessionAttr("role", "TEACHER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].studentNumber").value("S-4"));

        verify(service).getRemarksByTeacherAndSection(eq(7L), eq(Level.GRADE_1), eq(Section.RAINBOW), any(PageRequest.class));
    }

    @Test
    public void createRemarks_withStudentFound_shouldPopulateAndSave() throws Exception {
        QuarterlyRemarks in = new QuarterlyRemarks();
        in.setStudentNumber("S-A");
        in.setRemarks("Good progress");

        Student student = new Student();
        student.setStudentNumber("S-A");
        student.setFirstName("Anna");
        student.setLastName("Lee");
        student.setGender("Female");

        QuarterlyRemarks saved = new QuarterlyRemarks();
        saved.setId(21L);
        saved.setStudentNumber("S-A");
        saved.setStudentName("Lee, Anna");
        saved.setGender("Female");
        saved.setRemarks("Good progress");

        when(studentRepository.findByStudentNumber("S-A")).thenReturn(Optional.of(student));
        when(service.saveRemarks(any(QuarterlyRemarks.class))).thenReturn(saved);

        mockMvc.perform(post("/api/remarks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(in)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(21))
                .andExpect(jsonPath("$.studentName").value("Lee, Anna"))
                .andExpect(jsonPath("$.gender").value("Female"));

        verify(service).saveRemarks(any(QuarterlyRemarks.class));
    }

    @Test
    public void createRemarks_studentNotFound_shouldReturn500() throws Exception {
        QuarterlyRemarks in = new QuarterlyRemarks();
        in.setStudentNumber("UNKNOWN");

        when(studentRepository.findByStudentNumber("UNKNOWN")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/remarks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(in)))
                .andExpect(status().isInternalServerError());

        verifyNoInteractions(service);
    }

    @Test
    public void updateRemarks_shouldReturnUpdated() throws Exception {
        QuarterlyRemarks updated = new QuarterlyRemarks();
        updated.setId(30L);
        updated.setRemarks("Updated remark");

        when(service.updateRemarks(eq(30L), any(QuarterlyRemarks.class))).thenReturn(updated);

        mockMvc.perform(put("/api/remarks/30")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(30))
                .andExpect(jsonPath("$.remarks").value("Updated remark"));

        verify(service).updateRemarks(eq(30L), any(QuarterlyRemarks.class));
    }

    @Test
    public void deleteRemarks_shouldInvokeService() throws Exception {
        doNothing().when(service).deleteRemarks(55L);

        mockMvc.perform(delete("/api/remarks/55"))
                .andExpect(status().isOk());

        verify(service).deleteRemarks(55L);
    }
}
