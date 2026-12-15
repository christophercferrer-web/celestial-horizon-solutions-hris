package com.sms.main.people.service;

import com.sms.main.people.entity.DisciplinaryAction;
import com.sms.main.people.repository.DisciplinaryActionRepository;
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
class DisciplinaryActionServiceTest {

    @Mock
    private DisciplinaryActionRepository repository;

    @Mock
    private EmployeeDetailsService employeeDetailsService;

    @InjectMocks
    private DisciplinaryActionService service;

    private DisciplinaryAction sampleAction;

    @BeforeEach
    void setUp() {
        sampleAction = new DisciplinaryAction();
        sampleAction.setId(1L);
        sampleAction.setUserId(10L);
        sampleAction.setEmployeeNumber("EMP-001");
        sampleAction.setEmployeeName("Cruz, Maria");
        sampleAction.setActionType("Written Warning");
        sampleAction.setActionDate(LocalDate.of(2026, 1, 15));
        sampleAction.setReason("Repeated tardiness");
        sampleAction.setDetails("HR meeting held");
        sampleAction.setRecordedBy("HR Manager");
        sampleAction.setCreatedDate(LocalDate.of(2026, 1, 15));
    }

    @Test
    void testGetAllDisciplinaryActions() {
        when(repository.findAll(any(org.springframework.data.domain.Pageable.class)))
            .thenReturn(new PageImpl<>(java.util.List.of(sampleAction)));

        Page<DisciplinaryAction> result = service.getAllDisciplinaryActions(PageRequest.of(0, 20));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getActionType()).isEqualTo("Written Warning");
    }

    @Test
    void testGetDisciplinaryActionsByUserId() {
        when(repository.findByUserId(eq(10L), any(org.springframework.data.domain.Pageable.class)))
            .thenReturn(new PageImpl<>(java.util.List.of(sampleAction)));

        Page<DisciplinaryAction> result = service.getDisciplinaryActionsByUserId(10L, PageRequest.of(0, 20));

        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void testGetDisciplinaryActionByIdFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleAction));

        DisciplinaryAction result = service.getDisciplinaryActionById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmployeeNumber()).isEqualTo("EMP-001");
    }

    @Test
    void testGetDisciplinaryActionByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getDisciplinaryActionById(99L));
    }

    @Test
    void testSaveDisciplinaryActionDenormalizesEmployee() {
        com.sms.main.people.dto.EmployeeDetailsDTO dto = new com.sms.main.people.dto.EmployeeDetailsDTO();
        dto.setEmployeeNumber("EMP-001");
        dto.setFullName("Cruz, Maria");

        DisciplinaryAction input = new DisciplinaryAction();
        input.setUserId(10L);
        input.setActionType("Verbal Warning");
        input.setActionDate(LocalDate.of(2026, 2, 1));
        input.setReason("Minor infraction");

        when(employeeDetailsService.getEmployee(10L)).thenReturn(java.util.Optional.of(dto));
        when(repository.save(any(DisciplinaryAction.class))).thenAnswer(inv -> inv.getArgument(0));

        DisciplinaryAction result = service.saveDisciplinaryAction(input);

        assertThat(result.getEmployeeNumber()).isEqualTo("EMP-001");
        assertThat(result.getEmployeeName()).isEqualTo("Cruz, Maria");
        assertThat(result.getCreatedDate()).isNotNull();
    }

    @Test
    void testDeleteDisciplinaryActionFound() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.deleteDisciplinaryAction(1L);

        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteDisciplinaryActionNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> service.deleteDisciplinaryAction(99L));
        verify(repository, never()).deleteById(99L);
    }
}