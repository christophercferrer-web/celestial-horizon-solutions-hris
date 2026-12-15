package com.sms.main.health.service;

import com.sms.main.health.entity.MedicalActivity;
import com.sms.main.health.repository.MedicalActivityRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MedicalActivityServiceTest {

    @Mock
    private MedicalActivityRepository repository;

    @InjectMocks
    private MedicalActivityService service;

    @Test
    void saveActivity_delegatesToRepository() {
        MedicalActivity m = new MedicalActivity();
        m.setPerformedBy("Nurse A");
        m.setActivityType("Check-up");
        m.setActivityDate(LocalDateTime.now());

        when(repository.save(m)).thenReturn(m);

        MedicalActivity result = service.saveActivity(m);

        assertEquals(m, result);
        verify(repository, times(1)).save(m);
    }

    @Test
    void getActivitiesByRecord_delegatesToRepository() {
        when(repository.findByStudentMedicalRecordIdOrderByActivityDateDesc(10L))
                .thenReturn(List.of(new MedicalActivity()));

        var list = service.getActivitiesByRecord(10L);

        assertEquals(1, list.size());
        verify(repository).findByStudentMedicalRecordIdOrderByActivityDateDesc(10L);
    }
}
