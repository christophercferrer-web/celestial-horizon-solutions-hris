package com.sms.main.people.service;

import com.sms.main.people.entity.TrainingRecord;
import com.sms.main.people.repository.TrainingRecordRepository;
import com.sms.main.people.service.EmployeeDetailsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingRecordServiceTest {

    @Mock
    private TrainingRecordRepository repository;

    @Mock
    private EmployeeDetailsService employeeDetailsService;

    @InjectMocks
    private TrainingRecordService service;

    private TrainingRecord sampleRecord;

    @BeforeEach
    void setUp() {
        sampleRecord = new TrainingRecord();
        sampleRecord.setId(1L);
        sampleRecord.setUserId(10L);
        sampleRecord.setEmployeeNumber("EMP-001");
        sampleRecord.setEmployeeName("Cruz, Maria");
        sampleRecord.setTrainingName("First Aid Training");
        sampleRecord.setTrainingProvider("Red Cross");
        sampleRecord.setStartDate(LocalDate.of(2026, 1, 10));
        sampleRecord.setEndDate(LocalDate.of(2026, 1, 12));
        sampleRecord.setCertificationExpiry(LocalDate.of(2027, 1, 12));
        sampleRecord.setHours(16);
        sampleRecord.setDetails("CPR and AED certification");
        sampleRecord.setCreatedDate(LocalDate.of(2026, 1, 10));
    }

    @Test
    void testGetAllTrainingRecords() {
        when(repository.findAll(any(org.springframework.data.domain.Pageable.class)))
            .thenReturn(new PageImpl<>(java.util.List.of(sampleRecord)));

        Page<TrainingRecord> result = service.getAllTrainingRecords(PageRequest.of(0, 20));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getTrainingName()).isEqualTo("First Aid Training");
    }

    @Test
    void testGetTrainingRecordsByUserId() {
        when(repository.findByUserId(eq(10L), any(org.springframework.data.domain.Pageable.class)))
            .thenReturn(new PageImpl<>(java.util.List.of(sampleRecord)));

        Page<TrainingRecord> result = service.getTrainingRecordsByUserId(10L, PageRequest.of(0, 20));

        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void testGetTrainingRecordByIdFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleRecord));

        TrainingRecord result = service.getTrainingRecordById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmployeeNumber()).isEqualTo("EMP-001");
    }

    @Test
    void testGetTrainingRecordByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getTrainingRecordById(99L));
    }

    @Test
    void testSaveTrainingRecordDenormalizesEmployee() {
        com.sms.main.people.dto.EmployeeDetailsDTO dto = new com.sms.main.people.dto.EmployeeDetailsDTO();
        dto.setEmployeeNumber("EMP-001");
        dto.setFullName("Cruz, Maria");

        TrainingRecord input = new TrainingRecord();
        input.setUserId(10L);
        input.setTrainingName("Fire Safety");
        input.setStartDate(LocalDate.of(2026, 2, 1));
        input.setEndDate(LocalDate.of(2026, 2, 2));

        when(employeeDetailsService.getEmployee(10L)).thenReturn(java.util.Optional.of(dto));
        when(repository.save(any(TrainingRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        TrainingRecord result = service.saveTrainingRecord(input);

        assertThat(result.getEmployeeNumber()).isEqualTo("EMP-001");
        assertThat(result.getEmployeeName()).isEqualTo("Cruz, Maria");
        assertThat(result.getCreatedDate()).isNotNull();
    }

    @Test
    void testDeleteTrainingRecordFound() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.deleteTrainingRecord(1L);

        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteTrainingRecordNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> service.deleteTrainingRecord(99L));
        verify(repository, never()).deleteById(99L);
    }
}