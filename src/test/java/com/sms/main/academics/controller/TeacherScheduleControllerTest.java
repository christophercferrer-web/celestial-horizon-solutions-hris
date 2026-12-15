package com.sms.main.academics.controller;

import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.TeacherSchedule;
import com.sms.main.academics.service.TeacherScheduleService;
import com.sms.main.shared.entity.Section;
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

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TeacherScheduleController.class)
@AutoConfigureMockMvc(addFilters = false)
class TeacherScheduleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TeacherScheduleService scheduleService;

    @Test
    void testCreateSchedule() throws Exception {
        TeacherSchedule schedule = new TeacherSchedule();
        schedule.setId(1L);
        schedule.setTeacherId(100L);

        when(scheduleService.saveSchedule(Mockito.any(TeacherSchedule.class))).thenReturn(schedule);

        mockMvc.perform(post("/api/schedules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"teacherId\":100}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teacherId").value(100));
    }

    @Test
    void testGetAllSchedules() throws Exception {
        TeacherSchedule schedule = new TeacherSchedule();
        schedule.setId(2L);
        schedule.setTeacherId(101L);
        schedule.setSubjectName("Math");
        schedule.setLevel(Level.GRADE_1);
        schedule.setSection(Section.RAINBOW);
        schedule.setStartTime(LocalTime.of(8, 0));
        schedule.setEndTime(LocalTime.of(9, 0));

        // No schoolYear param, so the controller forwards null and the service falls
        // back to the unfiltered listing.
        when(scheduleService.getAllSchedulesBySchoolYear(isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(schedule), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/schedules?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].teacherId").value(101));
    }

    @Test
    void testGetAllSchedulesScopedToSchoolYear() throws Exception {
        TeacherSchedule schedule = new TeacherSchedule();
        schedule.setId(5L);
        schedule.setTeacherId(104L);
        schedule.setSchoolYear("2027-2028");

        when(scheduleService.getAllSchedulesBySchoolYear(eq("2027-2028"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(schedule), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/schedules?page=0&size=10&schoolYear=2027-2028"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].schoolYear").value("2027-2028"));

        verify(scheduleService).getAllSchedulesBySchoolYear(eq("2027-2028"), any(Pageable.class));
    }

    @Test
    void testGetScheduleByIdFound() throws Exception {
        TeacherSchedule schedule = new TeacherSchedule();
        schedule.setId(3L);
        schedule.setTeacherId(102L);

        when(scheduleService.getScheduleById(3L)).thenReturn(Optional.of(schedule));

        mockMvc.perform(get("/api/schedules/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teacherId").value(102));
    }

    @Test
    void testGetSchedulesByTeacher() throws Exception {
        TeacherSchedule schedule = new TeacherSchedule();
        schedule.setId(4L);
        schedule.setTeacherId(103L);

        when(scheduleService.getSchedulesByTeacherIdAndSchoolYear(eq(103L), isNull()))
                .thenReturn(List.of(schedule));

        mockMvc.perform(get("/api/schedules/teacher/103"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(4));
    }

    @Test
    void testGetSchedulesByLevelAndSection() throws Exception {
        TeacherSchedule schedule = new TeacherSchedule();
        schedule.setId(5L);
        schedule.setLevel(Level.GRADE_1);
        schedule.setSection(Section.RAINBOW);

        when(scheduleService.getSchedulesByLevelAndSection(Level.GRADE_1, Section.RAINBOW))
                .thenReturn(List.of(schedule));

        mockMvc.perform(get("/api/schedules/by-level-section?level=GRADE_1&section=RAINBOW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].level").value("GRADE_1"));
    }

    @Test
    void testUpdateSchedule() throws Exception {
        TeacherSchedule schedule = new TeacherSchedule();
        schedule.setId(6L);
        schedule.setTeacherId(104L);

        when(scheduleService.updateSchedule(eq(6L), Mockito.any(TeacherSchedule.class))).thenReturn(schedule);

        mockMvc.perform(put("/api/schedules/6")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"teacherId\":104}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teacherId").value(104));
    }
}
