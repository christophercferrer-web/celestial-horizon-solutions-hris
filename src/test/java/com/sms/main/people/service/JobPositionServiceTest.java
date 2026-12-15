package com.sms.main.people.service;

import com.sms.main.people.entity.JobPosition;
import com.sms.main.people.repository.JobPositionRepository;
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
class JobPositionServiceTest {

    @Mock
    private JobPositionRepository repository;

    @InjectMocks
    private JobPositionService service;

    private JobPosition sampleJobPosition;

    @BeforeEach
    void setUp() {
        sampleJobPosition = new JobPosition();
        sampleJobPosition.setId(1L);
        sampleJobPosition.setPositionCode("TEACH");
        sampleJobPosition.setPositionTitle("Teacher");
        sampleJobPosition.setIsActive(true);
    }

    @Test
    void testGetAllJobPositions() {
        when(repository.findAll(any(org.springframework.data.domain.Pageable.class)))
            .thenReturn(new PageImpl<>(java.util.List.of(sampleJobPosition)));

        Page<JobPosition> result = service.getAllJobPositions(PageRequest.of(0, 20));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getPositionCode()).isEqualTo("TEACH");
    }

    @Test
    void testGetActiveJobPositions() {
        when(repository.findByIsActive(eq(true), any(org.springframework.data.domain.Pageable.class)))
            .thenReturn(new PageImpl<>(java.util.List.of(sampleJobPosition)));

        Page<JobPosition> result = service.getActiveJobPositions(PageRequest.of(0, 20));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getIsActive()).isTrue();
    }

    @Test
    void testGetJobPositionByIdFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleJobPosition));

        JobPosition result = service.getJobPositionById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getPositionTitle()).isEqualTo("Teacher");
    }

    @Test
    void testGetJobPositionByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getJobPositionById(99L));
    }

    @Test
    void testSaveJobPosition() {
        when(repository.save(any(JobPosition.class))).thenReturn(sampleJobPosition);

        JobPosition result = service.saveJobPosition(sampleJobPosition);

        assertThat(result.getPositionCode()).isEqualTo("TEACH");
        verify(repository).save(sampleJobPosition);
    }

    @Test
    void testDeleteJobPositionFound() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.deleteJobPosition(1L);

        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteJobPositionNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> service.deleteJobPosition(99L));
        verify(repository, never()).deleteById(99L);
    }
}