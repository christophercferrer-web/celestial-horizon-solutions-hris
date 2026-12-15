package com.sms.main.students.service;

import com.sms.main.students.entity.StudentActivity;
import com.sms.main.students.repository.StudentActivityRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentActivityServiceTest {

    @Mock
    private StudentActivityRepository repository;

    @InjectMocks
    private StudentActivityService service;

    @Test
    void recordActivity_delegatesToRepository() {
        StudentActivity a = new StudentActivity();
        when(repository.save(a)).thenReturn(a);

        var res = service.recordActivity(a);
        assertEquals(a, res);
        verify(repository).save(a);
    }

    @Test
    void getTimeline_delegatesToRepository() {
        StudentActivity a = new StudentActivity();
        when(repository.findByStudentNumberOrderByActivityDateDesc(org.mockito.Mockito.eq("S001"), org.mockito.Mockito.any()))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(a)));

        var page = service.getTimeline("S001", org.springframework.data.domain.PageRequest.of(0, 10));
        assertEquals(1, page.getTotalElements());
        verify(repository).findByStudentNumberOrderByActivityDateDesc(org.mockito.Mockito.eq("S001"), org.mockito.Mockito.any());
    }

    @Test
    void getTimeline_withDateRange_widensBoundsToWholeDays() {
        when(repository.findTimelineByDateRange(any(), any(), any(), any()))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of()));

        service.getTimeline(
                "S001",
                java.time.LocalDate.of(2026, 8, 1),
                java.time.LocalDate.of(2027, 7, 31),
                org.springframework.data.domain.PageRequest.of(0, 10));

        // The end bound must reach the last instant of 31 July, otherwise activities
        // logged later that same day fall outside the school-year window.
        verify(repository).findTimelineByDateRange(
                eq("S001"),
                eq(java.time.LocalDateTime.of(2026, 8, 1, 0, 0)),
                eq(java.time.LocalDateTime.of(2027, 7, 31, 23, 59, 59, 999_999_999)),
                any());
    }

    @Test
    void getTimeline_withOpenEndedRange_leavesMissingBoundNull() {
        when(repository.findTimelineByDateRange(any(), any(), any(), any()))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of()));

        service.getTimeline(
                "S001",
                java.time.LocalDate.of(2026, 8, 1),
                null,
                org.springframework.data.domain.PageRequest.of(0, 10));

        verify(repository).findTimelineByDateRange(
                eq("S001"),
                eq(java.time.LocalDateTime.of(2026, 8, 1, 0, 0)),
                isNull(),
                any());
    }

    @Test
    void getActivity_returnsActivityById() {
        StudentActivity activity = new StudentActivity();
        activity.setId(12L);
        when(repository.findById(12L)).thenReturn(Optional.of(activity));

        assertEquals(activity, service.getActivity(12L));
    }

    @Test
    void updateActivity_preservesIdAndActivityDate() {
        StudentActivity existing = new StudentActivity();
        existing.setId(12L);
        existing.setActivityDate(java.time.LocalDateTime.of(2026, 9, 9, 8, 30));
        StudentActivity update = new StudentActivity();
        update.setStudentNumber("S002");
        when(repository.findById(12L)).thenReturn(Optional.of(existing));
        when(repository.save(update)).thenReturn(update);

        StudentActivity result = service.updateActivity(12L, update);

        assertEquals(12L, result.getId());
        assertEquals(existing.getActivityDate(), result.getActivityDate());
        verify(repository).save(update);
    }
}
