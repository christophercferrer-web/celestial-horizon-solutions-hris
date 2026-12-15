package com.sms.main.students.service;

import com.sms.main.students.entity.StudentAttendance;
import com.sms.main.students.repository.StudentAttendanceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentAttendanceServiceTest {

    @Mock
    private StudentAttendanceRepository repository;

    @InjectMocks
    private StudentAttendanceService service;

    @Test
    void saveAttendance_delegatesToRepository() {
        StudentAttendance a = new StudentAttendance();
        when(repository.save(a)).thenReturn(a);

        var res = service.saveAttendance(a);
        assertEquals(a, res);
        verify(repository).save(a);
    }

    @Test
    void getAttendanceByStudentNumber_delegatesToRepository() {
        StudentAttendance a = new StudentAttendance();
        when(repository.findByStudentNumber(org.mockito.Mockito.eq("S001"), org.mockito.Mockito.any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(a)));

        var page = service.getAttendanceByStudentNumber("S001", org.springframework.data.domain.PageRequest.of(0, 10));
        assertEquals(1, page.getTotalElements());
        verify(repository).findByStudentNumber(org.mockito.Mockito.eq("S001"), org.mockito.Mockito.any(org.springframework.data.domain.Pageable.class));
    }
}
