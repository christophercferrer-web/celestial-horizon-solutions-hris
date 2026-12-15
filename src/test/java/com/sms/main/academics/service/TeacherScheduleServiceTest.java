package com.sms.main.academics.service;

import com.sms.main.academics.entity.TeacherSchedule;
import com.sms.main.academics.repository.TeacherScheduleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeacherScheduleServiceTest {

    @Mock
    private TeacherScheduleRepository repository;

    @InjectMocks
    private TeacherScheduleService service;

    @Test
    void getSchedulesByTeacherId_delegatesToRepository() {
        TeacherSchedule s = new TeacherSchedule();
        s.setId(1L);
        when(repository.findByTeacherId(10L)).thenReturn(List.of(s));

        var list = service.getSchedulesByTeacherId(10L);
        assertEquals(1, list.size());
        verify(repository).findByTeacherId(10L);
    }
}
