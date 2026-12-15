package com.sms.main.people.service;

import com.sms.main.people.entity.LeaveType;
import com.sms.main.people.repository.LeaveTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveTypeServiceTest {

    @Mock
    private LeaveTypeRepository repository;

    @InjectMocks
    private LeaveTypeService service;

    private LeaveType sampleLeaveType;

    @BeforeEach
    void setUp() {
        sampleLeaveType = new LeaveType();
        sampleLeaveType.setId(1L);
        sampleLeaveType.setLeaveType("SICK");
        sampleLeaveType.setDescription("Sick Leave");
        sampleLeaveType.setAnnualCredits(10);
        sampleLeaveType.setIsActive(true);
    }

    @Test
    void testGetAllLeaveTypes() {
        when(repository.findAll(any(org.springframework.data.domain.Pageable.class)))
            .thenReturn(new PageImpl<>(java.util.List.of(sampleLeaveType)));

        Page<LeaveType> result = service.getAllLeaveTypes(PageRequest.of(0, 20));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getLeaveType()).isEqualTo("SICK");
    }

    @Test
    void testGetActiveLeaveTypes() {
        when(repository.findByIsActive(eq(true), any(org.springframework.data.domain.Pageable.class)))
            .thenReturn(new PageImpl<>(java.util.List.of(sampleLeaveType)));

        Page<LeaveType> result = service.getActiveLeaveTypes(PageRequest.of(0, 20));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getIsActive()).isTrue();
    }

    @Test
    void testGetLeaveTypeByIdFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleLeaveType));

        LeaveType result = service.getLeaveTypeById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getLeaveType()).isEqualTo("SICK");
    }

    @Test
    void testGetLeaveTypeByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getLeaveTypeById(99L));
    }

    @Test
    void testSaveLeaveType() {
        when(repository.save(any(LeaveType.class))).thenReturn(sampleLeaveType);

        LeaveType result = service.saveLeaveType(sampleLeaveType);

        assertThat(result.getLeaveType()).isEqualTo("SICK");
        verify(repository).save(sampleLeaveType);
    }

    @Test
    void testDeleteLeaveTypeFound() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.deleteLeaveType(1L);

        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteLeaveTypeNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> service.deleteLeaveType(99L));
        verify(repository, never()).deleteById(99L);
    }
}