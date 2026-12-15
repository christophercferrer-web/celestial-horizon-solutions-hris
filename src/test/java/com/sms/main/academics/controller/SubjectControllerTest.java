package com.sms.main.academics.controller;

import com.sms.main.academics.entity.Subject;
import com.sms.main.academics.service.SubjectService;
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
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SubjectController.class)
@AutoConfigureMockMvc(addFilters = false)
class SubjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SubjectService subjectService;

    @Test
    void testCreateSubject() throws Exception {
        Subject subject = new Subject();
        subject.setId(1L);
        subject.setName("Mathematics");

        when(subjectService.saveSubject(Mockito.any(Subject.class))).thenReturn(subject);

        mockMvc.perform(post("/api/subjects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mathematics\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mathematics"));
    }

    @Test
    void testGetSubjects() throws Exception {
        Subject subject = new Subject();
        subject.setId(2L);
        subject.setName("English");

        when(subjectService.getAllSubjects(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(subject), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/subjects?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("English"));
    }

    @Test
    void testGetSubjectById() throws Exception {
        Subject subject = new Subject();
        subject.setId(3L);
        subject.setName("Science");
        subject.setIsAcademic(true);

        when(subjectService.getSubjectById(3L)).thenReturn(Optional.of(subject));

        mockMvc.perform(get("/api/subjects/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Science"))
                .andExpect(jsonPath("$.isAcademic").value(true));
    }

    @Test
    void testUpdateSubject() throws Exception {
        Subject subject = new Subject();
        subject.setId(4L);
        subject.setName("History");

        when(subjectService.saveSubject(Mockito.any(Subject.class))).thenReturn(subject);

        mockMvc.perform(put("/api/subjects/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"History\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("History"));
    }
}
