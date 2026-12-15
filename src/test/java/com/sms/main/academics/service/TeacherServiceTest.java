package com.sms.main.academics.service;

import com.sms.main.academics.entity.Teacher;
import com.sms.main.academics.repository.TeacherRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeacherServiceTest {

    @Mock
    private TeacherRepository repository;

    @InjectMocks
    private TeacherService service;

    @Test
    void saveTeacher_delegatesToRepository() {
        Teacher t = new Teacher();
        t.setId(1L);
        when(repository.save(t)).thenReturn(t);

        var res = service.saveTeacher(t);
        assertEquals(t, res);
        verify(repository).save(t);
    }

    @Test
    void getTeacherById_delegatesToRepository() {
        Teacher t = new Teacher();
        t.setId(2L);
        when(repository.findById(2L)).thenReturn(Optional.of(t));

        var opt = service.getTeacherById(2L);
        assertEquals(true, opt.isPresent());
        verify(repository).findById(2L);
    }
}
