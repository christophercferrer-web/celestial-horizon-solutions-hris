package com.sms.main.academics.controller;

import com.sms.main.academics.entity.Grade;
import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.Quarter;
import com.sms.main.academics.service.GradeService;
import com.sms.main.shared.entity.Section;
import com.sms.main.students.entity.Student;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GradeController.class)
@AutoConfigureMockMvc(addFilters = false)
class GradeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GradeService gradeService;

    @Test
    void testCreateGrade() throws Exception {
        Grade grade = new Grade();
        grade.setId(1L);
        grade.setStudentName("Jane Doe");

        when(gradeService.createGradeWithStudentInfo(Mockito.any(Grade.class))).thenReturn(grade);

        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentName\":\"Jane Doe\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.studentName").value("Jane Doe"));
    }

    @Test
    void testGetAllGradesAsAdmin() throws Exception {
        Grade grade = new Grade();
        grade.setId(2L);
        grade.setStudentName("John Smith");

        Page<Grade> page = new PageImpl<>(List.of(grade), PageRequest.of(0, 10), 1);

        when(gradeService.getAllGrades(any(Pageable.class), eq((Quarter) null), eq((String) null))).thenReturn(page);

        mockMvc.perform(get("/api/grades?page=0&size=10").sessionAttr("role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].studentName").value("John Smith"));
    }

    @Test
    void testTeacherCanFilterOwnGradesWithoutSubject() throws Exception {
        when(gradeService.getGradesByTeacherAndSubject(
                eq(3L), eq(null), eq(Level.GRADE_2), eq(Section.SKY), eq(null), eq((String) null), any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/api/grades")
                        .param("teacherId", "3")
                        .param("level", "GRADE_2")
                        .param("section", "SKY")
                        .sessionAttr("role", "TEACHER"))
                .andExpect(status().isOk());

        Mockito.verify(gradeService).getGradesByTeacherAndSubject(
                eq(3L), eq(null), eq(Level.GRADE_2), eq(Section.SKY), eq(null), eq((String) null), any(Pageable.class));
    }

    @Test
    void testTeacherWithoutTeacherFilterSeesAllSubjectsLikeAdmin() throws Exception {
        when(gradeService.getGradesByFilters(
                eq(null), eq(null), eq(Level.GRADE_4), eq(Section.CASSIOPEIA), eq(null), eq((String) null), any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/api/grades")
                        .param("level", "GRADE_4")
                        .param("section", "CASSIOPEIA")
                        .sessionAttr("role", "TEACHER"))
                .andExpect(status().isOk());

        Mockito.verify(gradeService).getGradesByFilters(
                eq(null), eq(null), eq(Level.GRADE_4), eq(Section.CASSIOPEIA), eq(null), eq((String) null), any(Pageable.class));
    }

    @Test
    void testTeacherWithoutAnyFilterSeesAllGradesLikeAdmin() throws Exception {
        when(gradeService.getGradesByFilters(
                eq(null), eq(null), eq((Level) null), eq((Section) null), eq((Quarter) null), eq((String) null), any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/api/grades")
                        .sessionAttr("role", "TEACHER"))
                .andExpect(status().isOk());

        Mockito.verify(gradeService).getGradesByFilters(
                eq(null), eq(null), eq((Level) null), eq((Section) null), eq((Quarter) null), eq((String) null), any(Pageable.class));
        Mockito.verify(gradeService, Mockito.never())
                .getGradesByTeacherAndSubject(any(), any(), any(), any(), any(), any(), any(Pageable.class));
    }

    @Test
    void testGetGradeById() throws Exception {
        Grade grade = new Grade();
        grade.setId(5L);
        grade.setStudentName("Student One");

        when(gradeService.getGradeById(5L)).thenReturn(Optional.of(grade));

        mockMvc.perform(get("/api/grades/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("Student One"));
    }

            @Test
            void testGetAverageGradesByQuarter() throws Exception {
            when(gradeService.getAverageGrades(eq(Level.PRESCHOOL), eq(null), eq(null), eq(Quarter.Q2), eq(null), any(Pageable.class)))
                .thenReturn(Page.empty());

            mockMvc.perform(get("/api/grades/average")
                    .param("level", "PRESCHOOL")
                    .param("quarter", "Q2"))
                .andExpect(status().isOk());

            Mockito.verify(gradeService).getAverageGrades(
                eq(Level.PRESCHOOL), eq(null), eq(null), eq(Quarter.Q2), eq(null), any(Pageable.class));
            }

            // The school year is optional: omitted means "no filter", which is what
            // every caller relied on before the parameter was added.
            @Test
            void testGetAverageGradesBySchoolYear() throws Exception {
            when(gradeService.getAverageGrades(
                eq(Level.PRESCHOOL), eq(null), eq(null), eq(null), eq("2027-2028"), any(Pageable.class)))
                .thenReturn(Page.empty());

            mockMvc.perform(get("/api/grades/average")
                    .param("level", "PRESCHOOL")
                    .param("schoolYear", "2027-2028"))
                .andExpect(status().isOk());

            Mockito.verify(gradeService).getAverageGrades(
                eq(Level.PRESCHOOL), eq(null), eq(null), eq(null), eq("2027-2028"), any(Pageable.class));
            }

    @Test
    void testUpdateGrade() throws Exception {
        Grade updated = new Grade();
        updated.setId(6L);
        updated.setStudentName("Updated Student");

        when(gradeService.partialUpdateGrade(eq(6L), any(Map.class))).thenReturn(updated);

        mockMvc.perform(put("/api/grades/6")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentName\":\"Updated Student\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("Updated Student"));
    }

    @Test
    void testDeleteGrade() throws Exception {
        mockMvc.perform(delete("/api/grades/7"))
                .andExpect(status().isOk())
                .andExpect(content().string("Grade with ID 7 deleted successfully."));
    }
}
