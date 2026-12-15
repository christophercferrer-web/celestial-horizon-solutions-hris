package com.sms.main.people.service;

import com.sms.main.people.entity.EmployeeSeparation;
import com.sms.main.people.repository.EmployeeSeparationRepository;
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
class EmployeeSeparationServiceTest {

    @Mock
    private EmployeeSeparationRepository repository;

    @Mock
    private EmployeeDetailsService employeeDetailsService;

    @InjectMocks
    private EmployeeSeparationService service;

    private EmployeeSeparation sampleSeparation;

    @BeforeEach
    void setUp() {
        sampleSeparation = new EmployeeSeparation();
        sampleSeparation.setId(1L);
        sampleSeparation.setUserId(10L);
        sampleSeparation.setEmployeeNumber("EMP-001");
        sampleSeparation.setEmployeeName("Cruz, Maria");
        sampleSeparation.setSeparationType("Resignation");
        sampleSeparation.setEffectiveDate(LocalDate.of(2026, 6, 30));
        sampleSeparation.setReason("Personal reasons");
        sampleSeparation.setExitClearance(true);
        sampleSeparation.setFinalSettlementStatus("Paid");
        sampleSeparation.setProcessedBy("HR Manager");
        sampleSeparation.setCreatedDate(LocalDate.of(2026, 6, 15));
    }

    @Test
    void testGetAllSeparations() {
        when(repository.findAll(any(org.springframework.data.domain.Pageable.class)))
            .thenReturn(new PageImpl<>(java.util.List.of(sampleSeparation)));

        Page<EmployeeSeparation> result = service.getAllSeparations(PageRequest.of(0, 20));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getSeparationType()).isEqualTo("Resignation");
    }

    @Test
    void testGetSeparationsByUserId() {
        when(repository.findByUserId(eq(10L), any(org.springframework.data.domain.Pageable.class)))
            .thenReturn(new PageImpl<>(java.util.List.of(sampleSeparation)));

        Page<EmployeeSeparation> result = service.getSeparationsByUserId(10L, PageRequest.of(0, 20));

        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void testGetSeparationByIdFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleSeparation));

        EmployeeSeparation result = service.getSeparationById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmployeeNumber()).isEqualTo("EMP-001");
    }

    @Test
    void testGetSeparationByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getSeparationById(99L));
    }

    @Test
    void testSaveSeparationDenormalizesEmployee() {
        com.sms.main.people.dto.EmployeeDetailsDTO dto = new com.sms.main.people.dto.EmployeeDetailsDTO();
        dto.setEmployeeNumber("EMP-001");
        dto.setFullName("Cruz, Maria");

        EmployeeSeparation input = new EmployeeSeparation();
        input.setUserId(10L);
        input.setSeparationType("Retirement");
        input.setEffectiveDate(LocalDate.of(2026, 12, 31));
        input.setReason("Age retirement");

        when(employeeDetailsService.getEmployee(10L)).thenReturn(java.util.Optional.of(dto));
        when(repository.save(any(EmployeeSeparation.class))).thenAnswer(inv -> inv.getArgument(0));

        EmployeeSeparation result = service.saveSeparation(input);

        assertThat(result.getEmployeeNumber()).isEqualTo("EMP-001");
        assertThat(result.getEmployeeName()).isEqualTo("Cruz, Maria");
        assertThat(result.getCreatedDate()).isNotNull();
    }

    @Test
    void testDeleteSeparationFound() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.deleteSeparation(1L);

        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteSeparationNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> service.deleteSeparation(99L));
        verify(repository, never()).deleteById(99L);
    }
}