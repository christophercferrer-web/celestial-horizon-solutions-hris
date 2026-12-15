package com.sms.main.people.repository;

import com.sms.main.people.entity.Leave;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class LeaveRepositoryTest {

    @Autowired
    private LeaveRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    @Test
    void testFindByUserId() {
        Leave leave = new Leave();
        leave.setUserId(10L);
        leave.setEmployeeNumber("EMP-001");
        leave.setLeaveType("SICK");
        leave.setStartDate(LocalDate.of(2026, 1, 15));
        leave.setEndDate(LocalDate.of(2026, 1, 16));
        leave.setStatus("PENDING");

        repository.save(leave);

        List<Leave> result = repository.findByUserId(10L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo("PENDING");
    }

    @Test
    void testFindByStatus() {
        Leave leave = new Leave();
        leave.setUserId(10L);
        leave.setEmployeeNumber("EMP-001");
        leave.setLeaveType("VACATION");
        leave.setStartDate(LocalDate.of(2026, 2, 1));
        leave.setEndDate(LocalDate.of(2026, 2, 5));
        leave.setStatus("PENDING");

        repository.save(leave);

        List<Leave> result = repository.findByStatus("PENDING");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLeaveType()).isEqualTo("VACATION");
    }
}