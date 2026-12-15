package com.sms.main.academics.controller;

import com.sms.main.academics.entity.InitialGrade;
import com.sms.main.academics.entity.Level;
import com.sms.main.academics.service.InitialGradeService;
import com.sms.main.shared.entity.Section;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InitialGradeController.class)
@AutoConfigureMockMvc(addFilters = false)
public class InitialGradeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InitialGradeService initialGradeService;

    @Test
    public void getInitialGrades_withoutRole_shouldReturn500() throws Exception {
        mockMvc.perform(get("/api/initial-grades"))
                .andExpect(status().isInternalServerError());

        verifyNoInteractions(initialGradeService);
    }

    @Test
    public void getInitialGrades_asAdmin_shouldReturnPage() throws Exception {
        InitialGrade grade = new InitialGrade();
        grade.setStudentNumber("SN-1");
        grade.setStudentName("Doe, Jane");

        when(initialGradeService.getAllInitialGrades(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(grade)));

        mockMvc.perform(get("/api/initial-grades")
                .sessionAttr("role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].studentNumber").value("SN-1"))
                .andExpect(jsonPath("$.content[0].studentName").value("Doe, Jane"));

        verify(initialGradeService).getAllInitialGrades(any(PageRequest.class));
    }

    @Test
    public void getInitialGrades_asTeacher_shouldDelegateToTeacherService() throws Exception {
        InitialGrade grade = new InitialGrade();
        grade.setStudentNumber("SN-2");
        grade.setStudentName("Smith, John");

        when(initialGradeService.getInitialGrades(eq(7L), eq(3L), eq(Level.GRADE_1), eq(Section.RAINBOW), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(grade)));

        mockMvc.perform(get("/api/initial-grades")
                .param("teacherId", "7")
                .param("subjectId", "3")
                .param("level", "GRADE_1")
                .param("section", "RAINBOW")
                .sessionAttr("role", "TEACHER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].studentNumber").value("SN-2"))
                .andExpect(jsonPath("$.content[0].studentName").value("Smith, John"));

        verify(initialGradeService).getInitialGrades(eq(7L), eq(3L), eq(Level.GRADE_1), eq(Section.RAINBOW), any(PageRequest.class));
    }
}
