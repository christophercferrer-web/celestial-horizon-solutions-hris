package com.sms.main.people.service;

import com.sms.main.people.entity.PerformanceEvaluation;
import com.sms.main.people.repository.PerformanceEvaluationRepository;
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
class PerformanceEvaluationServiceTest {

    @Mock
    private PerformanceEvaluationRepository repository;

    @Mock
    private EmployeeDetailsService employeeDetailsService;

    @InjectMocks
    private PerformanceEvaluationService service;

    private PerformanceEvaluation sampleEvaluation;

    @BeforeEach
    void setUp() {
        sampleEvaluation = new PerformanceEvaluation();
        sampleEvaluation.setId(1L);
        sampleEvaluation.setUserId(10L);
        sampleEvaluation.setEmployeeNumber("EMP-001");
        sampleEvaluation.setEmployeeName("Cruz, Maria");
        sampleEvaluation.setReviewPeriod("2026 Q1");
        sampleEvaluation.setReviewDate(LocalDate.of(2026, 3, 31));
        sampleEvaluation.setReviewer("Principal");
        sampleEvaluation.setRating("Exceeds Expectations");
        sampleEvaluation.setGoals("Improve student outcomes");
        sampleEvaluation.setComments("Strong performance");
        sampleEvaluation.setCreatedDate(LocalDate.of(2026, 4, 1));
    }

    @Test
    void testGetAllEvaluations() {
        when(repository.findAll(any(org.springframework.data.domain.Pageable.class)))
            .thenReturn(new PageImpl<>(java.util.List.of(sampleEvaluation)));

        Page<PerformanceEvaluation> result = service.getAllEvaluations(PageRequest.of(0, 20));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getRating()).isEqualTo("Exceeds Expectations");
    }

    @Test
    void testGetEvaluationsByUserId() {
        when(repository.findByUserId(eq(10L), any(org.springframework.data.domain.Pageable.class)))
            .thenReturn(new PageImpl<>(java.util.List.of(sampleEvaluation)));

        Page<PerformanceEvaluation> result = service.getEvaluationsByUserId(10L, PageRequest.of(0, 20));

        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void testGetEvaluationByIdFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleEvaluation));

        PerformanceEvaluation result = service.getEvaluationById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmployeeNumber()).isEqualTo("EMP-001");
    }

    @Test
    void testGetEvaluationByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getEvaluationById(99L));
    }

    @Test
    void testSaveEvaluationDenormalizesEmployee() {
        com.sms.main.people.dto.EmployeeDetailsDTO dto = new com.sms.main.people.dto.EmployeeDetailsDTO();
        dto.setEmployeeNumber("EMP-001");
        dto.setFullName("Cruz, Maria");

        PerformanceEvaluation input = new PerformanceEvaluation();
        input.setUserId(10L);
        input.setReviewPeriod("2026 Q2");
        input.setReviewDate(LocalDate.of(2026, 6, 30));
        input.setRating("Meets Expectations");

        when(employeeDetailsService.getEmployee(10L)).thenReturn(java.util.Optional.of(dto));
        when(repository.save(any(PerformanceEvaluation.class))).thenAnswer(inv -> inv.getArgument(0));

        PerformanceEvaluation result = service.saveEvaluation(input);

        assertThat(result.getEmployeeNumber()).isEqualTo("EMP-001");
        assertThat(result.getEmployeeName()).isEqualTo("Cruz, Maria");
        assertThat(result.getCreatedDate()).isNotNull();
    }

    @Test
    void testDeleteEvaluationFound() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.deleteEvaluation(1L);

        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteEvaluationNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> service.deleteEvaluation(99L));
        verify(repository, never()).deleteById(99L);
    }
}