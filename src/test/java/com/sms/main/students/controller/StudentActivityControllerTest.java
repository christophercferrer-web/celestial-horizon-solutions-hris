package com.sms.main.students.controller;

import com.sms.main.students.entity.StudentActivity;
import com.sms.main.students.service.StudentActivityService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudentActivityController.class)
@AutoConfigureMockMvc(addFilters = false)
public class StudentActivityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private StudentActivityService service;

    @Test
    public void recordActivity_shouldReturnSavedActivity() throws Exception {
        StudentActivity payload = new StudentActivity();
        payload.setStudentNumber("S-100");
        payload.setActivityType("Clinic");
        payload.setDescription("Visited clinic for fever");

        StudentActivity saved = new StudentActivity();
        saved.setId(55L);
        saved.setStudentNumber("S-100");
        saved.setActivityType("Clinic");
        saved.setDescription("Visited clinic for fever");
        saved.setActivityDate(LocalDateTime.now());

        when(service.recordActivity(any(StudentActivity.class))).thenReturn(saved);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "nurse-key");
        session.setAttribute("role", "NURSE");

        mockMvc.perform(post("/api/activities/record")
            .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(55))
                .andExpect(jsonPath("$.studentNumber").value("S-100"));
    }

    @Test
    public void recordActivity_shouldAllowStaff() throws Exception {
        StudentActivity payload = new StudentActivity();
        payload.setStudentNumber("S-101");
        when(service.recordActivity(any(StudentActivity.class))).thenReturn(payload);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "staff-key");
        session.setAttribute("role", "STAFF");

        mockMvc.perform(post("/api/activities/record")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk());
    }

    @Test
    public void recordActivity_shouldRejectExcludedRoles() throws Exception {
        StudentActivity payload = new StudentActivity();
        payload.setStudentNumber("S-102");

        for (String role : List.of("PARENT", "GUARDIAN", "MAINTENANCE")) {
            MockHttpSession session = new MockHttpSession();
            session.setAttribute("userKey", role.toLowerCase() + "-key");
            session.setAttribute("role", role);

            mockMvc.perform(post("/api/activities/record")
                    .session(session)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(payload)))
                    .andExpect(status().isForbidden());
        }

        verify(service, never()).recordActivity(any(StudentActivity.class));
    }

    @Test
    public void getTimeline_shouldReturnPagedActivities() throws Exception {
        StudentActivity a = new StudentActivity();
        a.setId(77L);
        a.setStudentNumber("S-200");
        a.setActivityType("Library");
        a.setDescription("Borrowed book");

        when(service.getTimeline(eq("S-200"), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(a), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/activities/student/S-200?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].studentNumber").value("S-200"))
                .andExpect(jsonPath("$.content[0].activityType").value("Library"));
    }

    @Test
    public void getTimeline_withSchoolYearRange_usesDateScopedLookup() throws Exception {
        StudentActivity a = new StudentActivity();
        a.setId(91L);
        a.setStudentNumber("S-200");

        when(service.getTimeline(eq("S-200"),
                                 eq(java.time.LocalDate.of(2026, 8, 1)),
                                 eq(java.time.LocalDate.of(2027, 7, 31)),
                                 any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(a), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/activities/student/S-200?page=0&size=10"
                        + "&startDate=2026-08-01&endDate=2027-07-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].studentNumber").value("S-200"));

        verify(service).getTimeline(eq("S-200"),
                                    eq(java.time.LocalDate.of(2026, 8, 1)),
                                    eq(java.time.LocalDate.of(2027, 7, 31)),
                                    any(PageRequest.class));
        // The unfiltered overload must not be used when a window is supplied.
        verify(service, never()).getTimeline(anyString(), any(PageRequest.class));
    }

    @Test
    public void getTimeline_withoutDateRange_stillUsesUnfilteredLookup() throws Exception {
        when(service.getTimeline(eq("S-200"), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        mockMvc.perform(get("/api/activities/student/S-200?page=0&size=10"))
                .andExpect(status().isOk());

        verify(service).getTimeline(eq("S-200"), any(PageRequest.class));
    }

    @Test
    public void getActivity_shouldReturnActivity() throws Exception {
        StudentActivity activity = new StudentActivity();
        activity.setId(88L);
        activity.setStudentNumber("S-300");
        when(service.getActivity(88L)).thenReturn(activity);

        mockMvc.perform(get("/api/activities/88"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(88))
                .andExpect(jsonPath("$.studentNumber").value("S-300"));
    }

    @Test
    public void updateActivity_shouldAllowAuthenticatedStaff() throws Exception {
        StudentActivity payload = new StudentActivity();
        payload.setStudentNumber("S-300");
        payload.setDescription("Updated activity");
        payload.setId(88L);
        when(service.updateActivity(eq(88L), any(StudentActivity.class))).thenReturn(payload);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userKey", "staff-key");
        session.setAttribute("role", "STAFF");

        mockMvc.perform(put("/api/activities/88")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Updated activity"));

        verify(service).updateActivity(eq(88L), any(StudentActivity.class));
    }
}
