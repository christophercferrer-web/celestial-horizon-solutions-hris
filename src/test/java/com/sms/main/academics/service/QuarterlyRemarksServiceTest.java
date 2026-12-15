package com.sms.main.academics.service;

import com.sms.main.academics.entity.QuarterlyRemarks;
import com.sms.main.academics.repository.QuarterlyRemarksRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuarterlyRemarksServiceTest {

    @Mock
    private QuarterlyRemarksRepository repository;

    @InjectMocks
    private QuarterlyRemarksService service;

    @Test
    void saveRemarks_delegatesToRepository() {
        QuarterlyRemarks r = new QuarterlyRemarks();
        r.setId(1L);
        when(repository.save(r)).thenReturn(r);

        var res = service.saveRemarks(r);
        assertEquals(r, res);
        verify(repository).save(r);
    }

    @Test
    void getById_delegatesToRepository() {
        QuarterlyRemarks r = new QuarterlyRemarks();
        r.setId(2L);
        when(repository.findById(2L)).thenReturn(Optional.of(r));

        var opt = service.getRemarksById(2L);
        assertEquals(true, opt.isPresent());
        verify(repository).findById(2L);
    }
}
