package com.sms.main.academics.controller;

import com.sms.main.academics.entity.CharacterTraits;
import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.Quarter;
import com.sms.main.academics.service.CharacterTraitsService;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CharacterTraitsController.class)
@AutoConfigureMockMvc(addFilters = false)
public class CharacterTraitsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CharacterTraitsService service;

    @MockBean
    private StudentRepository studentRepository;

    @Test
    public void createTraitsWithStudentInfo_shouldPopulateStudentInfoAndSave() throws Exception {
        CharacterTraits input = new CharacterTraits();
        input.setStudentNumber("S-001");
        input.setTraits1("Good");

        Student student = new Student();
        student.setStudentNumber("S-001");
        student.setFirstName("Jane");
        student.setLastName("Smith");
        student.setGender("Female");

        CharacterTraits saved = new CharacterTraits();
        saved.setId(10L);
        saved.setStudentNumber("S-001");
        saved.setStudentName("Smith, Jane");
        saved.setGender("Female");
        saved.setTraits1("Good");

        when(studentRepository.findByStudentNumber("S-001")).thenReturn(Optional.of(student));
        when(service.saveTraits(any(CharacterTraits.class))).thenReturn(saved);

        mockMvc.perform(post("/api/traits")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.studentNumber").value("S-001"))
                .andExpect(jsonPath("$.studentName").value("Smith, Jane"))
                .andExpect(jsonPath("$.gender").value("Female"));

        verify(service).saveTraits(any(CharacterTraits.class));
    }

    @Test
    public void createTraitsWithStudentInfo_shouldReturn500WhenStudentNotFound() throws Exception {
        CharacterTraits input = new CharacterTraits();
        input.setStudentNumber("UNKNOWN");

        when(studentRepository.findByStudentNumber("UNKNOWN")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/traits")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    public void getAllTraits_shouldThrowWhenNoRoleInSession() throws Exception {
        mockMvc.perform(get("/api/traits"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    public void getAllTraits_asAdmin_shouldReturnPageContent() throws Exception {
        CharacterTraits t = new CharacterTraits();
        t.setId(1L);
        t.setStudentNumber("S-1");

        when(service.getAllTraits(any(PageRequest.class))).thenReturn(new PageImpl<>(List.of(t)));

        mockMvc.perform(get("/api/traits").sessionAttr("role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].studentNumber").value("S-1"));

        verify(service).getAllTraits(any(PageRequest.class));
    }

    @Test
    public void getAllTraits_asTeacher_shouldDelegateToTeacherFilter() throws Exception {
        CharacterTraits t = new CharacterTraits();
        t.setId(2L);
        t.setStudentNumber("S-2");

        when(service.getTraitsByTeacherAndFilters(eq(5L), eq(Level.GRADE_1), eq(Section.RAINBOW), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(t)));

        mockMvc.perform(get("/api/traits")
                .param("teacherId", "5")
                .param("level", "GRADE_1")
                .param("section", "RAINBOW")
                .sessionAttr("role", "TEACHER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].studentNumber").value("S-2"));

        verify(service).getTraitsByTeacherAndFilters(eq(5L), eq(Level.GRADE_1), eq(Section.RAINBOW), any(PageRequest.class));
    }

    @Test
    public void getTraitsById_shouldReturnTrait() throws Exception {
        CharacterTraits t = new CharacterTraits();
        t.setId(33L);
        t.setStudentNumber("S-33");
        t.setTraits1("A");

        when(service.getTraitsById(33L)).thenReturn(t);

        mockMvc.perform(get("/api/traits/33"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(33))
                .andExpect(jsonPath("$.studentNumber").value("S-33"))
                .andExpect(jsonPath("$.traits1").value("A"));
    }

    @Test
    public void updateTraits_shouldPartiallyUpdateAndSave() throws Exception {
        CharacterTraits existing = new CharacterTraits();
        existing.setId(50L);
        existing.setTraits1("Old1");
        existing.setTraits2("Old2");
        existing.setQuarter(Quarter.Q1);

        CharacterTraits updated = new CharacterTraits();
        updated.setTraits1("New1");
        updated.setQuarter(Quarter.Q2);

        CharacterTraits saved = new CharacterTraits();
        saved.setId(50L);
        saved.setTraits1("New1");
        saved.setTraits2("Old2");
        saved.setQuarter(Quarter.Q2);

        when(service.getTraitsById(50L)).thenReturn(existing);
        when(service.saveTraits(any(CharacterTraits.class))).thenReturn(saved);

        mockMvc.perform(put("/api/traits/50")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(50))
                .andExpect(jsonPath("$.traits1").value("New1"))
                .andExpect(jsonPath("$.traits2").value("Old2"))
                .andExpect(jsonPath("$.quarter").value("Q2"));

        verify(service).getTraitsById(50L);
        verify(service).saveTraits(any(CharacterTraits.class));
    }

    @Test
    public void deleteTraits_shouldInvokeServiceDelete() throws Exception {
        mockMvc.perform(delete("/api/traits/77"))
                .andExpect(status().isOk());

        verify(service).deleteTraits(77L);
    }
}
