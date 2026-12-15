package com.sms.main.health.service;

import com.sms.main.health.entity.MedicalRecord;
import com.sms.main.health.repository.MedicalRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MedicalRecordServiceTest {

    @Mock
    private MedicalRecordRepository repository;

    @InjectMocks
    private MedicalRecordService service;

    @Test
    void createInitialRecord_delegatesToRepositoryWhenNotPresent() {
        when(repository.findByStudentNumber("S001")).thenReturn(Optional.empty());
        when(repository.save(org.mockito.Mockito.any())).thenAnswer(inv -> inv.getArgument(0));

        var rec = service.createInitialRecord("S001");
        assertEquals("S001", rec.getStudentNumber());
        verify(repository).findByStudentNumber("S001");
        verify(repository).save(org.mockito.Mockito.any());
    }

    @Test
    void getByStudentNumber_delegatesToRepository() {
        MedicalRecord r = new MedicalRecord();
        r.setStudentNumber("S002");
        when(repository.findByStudentNumber("S002")).thenReturn(Optional.of(r));

        var res = service.getByStudentNumber("S002");
        assertEquals("S002", res.getStudentNumber());
        verify(repository).findByStudentNumber("S002");
    }
}
