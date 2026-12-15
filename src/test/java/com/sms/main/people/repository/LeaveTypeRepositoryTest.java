package com.sms.main.people.repository;

import com.sms.main.people.entity.LeaveType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class LeaveTypeRepositoryTest {

    @Autowired
    private LeaveTypeRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    @Test
    void testFindByIsActive() {
        LeaveType active = new LeaveType();
        active.setLeaveType("SICK");
        active.setIsActive(true);
        LeaveType inactive = new LeaveType();
        inactive.setLeaveType("UNPAID");
        inactive.setIsActive(false);

        repository.save(active);
        repository.save(inactive);

        List<LeaveType> result = repository.findByIsActive(true, org.springframework.data.domain.PageRequest.of(0, 10)).getContent();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLeaveType()).isEqualTo("SICK");
    }
}