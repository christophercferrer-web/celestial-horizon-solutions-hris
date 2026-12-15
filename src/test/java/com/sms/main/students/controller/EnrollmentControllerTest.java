package com.sms.main.students.controller;

import com.sms.main.students.entity.Student;
import com.sms.main.students.service.EnrollmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EnrollmentController.class)
@AutoConfigureMockMvc(addFilters = false)
class EnrollmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EnrollmentService enrollmentService;

    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        session = new MockHttpSession();
    }

    @Test
    void testEnrollSuccess() throws Exception {
        session.setAttribute("userKey", "user123");

        MockMultipartFile image = new MockMultipartFile(
                "image", "test.png", MediaType.IMAGE_PNG_VALUE, "fakeimage".getBytes());

        when(enrollmentService.enroll(any(Student.class), Mockito.eq("user123")))
                .thenReturn("Enrollment successful");

        mockMvc.perform(multipart("/api/enrollment")
                        .file(image)
                        .session(session)
                        .param("firstName", "Alice")
                        .param("lastName", "Smith")
                        .param("lrn", "LRN001"))
                .andExpect(status().isOk())
                .andExpect(content().string("Enrollment successful"));
    }

    @Test
    void testEnrollUnauthorized() throws Exception {
        mockMvc.perform(multipart("/api/enrollment")
                        .param("firstName", "Bob")
                        .param("lrn", "LRN002"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Unauthorized"));
    }

    @Test
    void testGetImageNotFoundReturnsFallback() throws Exception {
        mockMvc.perform(get("/api/enrollment/images/nonexistent.png"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG));
    }

    @Test
    void testGetImageFound() throws Exception {
        // create a temporary file
        Path uploadDir = Paths.get("uploads");
        Files.createDirectories(uploadDir);
        Path filePath = uploadDir.resolve("test.png");
        try {
            Files.write(filePath, "fakeimage".getBytes());

            mockMvc.perform(get("/api/enrollment/images/test.png"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.IMAGE_PNG));
        } finally {
            Files.deleteIfExists(filePath);
        }
    }

}