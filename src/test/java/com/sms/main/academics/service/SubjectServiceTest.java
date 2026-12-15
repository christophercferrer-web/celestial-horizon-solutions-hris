package com.sms.main.academics.service;

import com.sms.main.academics.entity.Subject;
import com.sms.main.academics.repository.SubjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubjectServiceTest {

    @Mock
    private SubjectRepository repository;

    @InjectMocks
    private SubjectService service;

    @Test
    void saveSubject_delegatesToRepository() {
        Subject s = new Subject();
        s.setId(1L);
        s.setName("Math");
        when(repository.save(s)).thenReturn(s);

        var res = service.saveSubject(s);
        assertEquals(s, res);
        verify(repository).save(s);
    }

    @Test
    void getSubjectById_delegatesToRepository() {
        Subject s = new Subject();
        s.setId(2L);
        when(repository.findById(2L)).thenReturn(Optional.of(s));

        var res = service.getSubjectById(2L);
        assertEquals(Optional.of(s), res);
        verify(repository).findById(2L);
    }
}
