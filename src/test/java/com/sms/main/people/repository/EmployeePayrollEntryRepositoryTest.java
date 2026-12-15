package com.sms.main.people.repository;

import com.sms.main.people.entity.EmployeePayrollEntry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class EmployeePayrollEntryRepositoryTest {

    @Autowired
    private EmployeePayrollEntryRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    @Test
    void testFindByUserIdAndActiveTrueOrderByIdDesc() {
        EmployeePayrollEntry entry = new EmployeePayrollEntry();
        entry.setUserId(10L);
        entry.setEntryName("Basic Salary");
        entry.setEntryType("CREDIT");
        entry.setAmount(30000.0);
        entry.setAppliesToPeriod("BOTH");
        entry.setActive(true);

        repository.save(entry);

        List<EmployeePayrollEntry> result = repository.findByUserIdAndActiveTrueOrderByIdDesc(10L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEntryName()).isEqualTo("Basic Salary");
    }
}