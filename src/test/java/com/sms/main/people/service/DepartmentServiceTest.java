package com.sms.main.people.service;

import com.sms.main.people.entity.Department;
import com.sms.main.people.repository.DepartmentRepository;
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
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository repository;

    @InjectMocks
    private DepartmentService service;

    private Department sampleDepartment;

    @BeforeEach
    void setUp() {
        sampleDepartment = new Department();
        sampleDepartment.setId(1L);
        sampleDepartment.setDeptCode("ACAD");
        sampleDepartment.setDeptName("Academics");
        sampleDepartment.setIsActive(true);
    }

    @Test
    void testGetAllDepartments() {
        when(repository.findAll(any(org.springframework.data.domain.Pageable.class)))
            .thenReturn(new PageImpl<>(java.util.List.of(sampleDepartment)));

        Page<Department> result = service.getAllDepartments(PageRequest.of(0, 20));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getDeptCode()).isEqualTo("ACAD");
    }

    @Test
    void testGetActiveDepartments() {
        when(repository.findByIsActive(eq(true), any(org.springframework.data.domain.Pageable.class)))
            .thenReturn(new PageImpl<>(java.util.List.of(sampleDepartment)));

        Page<Department> result = service.getActiveDepartments(PageRequest.of(0, 20));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getIsActive()).isTrue();
    }

    @Test
    void testGetDepartmentByIdFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleDepartment));

        Department result = service.getDepartmentById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getDeptName()).isEqualTo("Academics");
    }

    @Test
    void testGetDepartmentByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getDepartmentById(99L));
    }

    @Test
    void testSaveDepartment() {
        when(repository.save(any(Department.class))).thenReturn(sampleDepartment);

        Department result = service.saveDepartment(sampleDepartment);

        assertThat(result.getDeptCode()).isEqualTo("ACAD");
        verify(repository).save(sampleDepartment);
    }

    @Test
    void testDeleteDepartmentFound() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.deleteDepartment(1L);

        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteDepartmentNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> service.deleteDepartment(99L));
        verify(repository, never()).deleteById(99L);
    }
}