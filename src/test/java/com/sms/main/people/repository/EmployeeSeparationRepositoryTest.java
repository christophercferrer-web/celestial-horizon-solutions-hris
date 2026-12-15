package com.sms.main.people.repository;

import com.sms.main.people.entity.EmployeeSeparation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class EmployeeSeparationRepositoryTest {

    @Autowired
    private EmployeeSeparationRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    @Test
    void testFindByUserId() {
        EmployeeSeparation sep = new EmployeeSeparation();
        sep.setUserId(10L);
        sep.setEmployeeNumber("EMP-001");
        sep.setSeparationType("Resignation");
        sep.setEffectiveDate(LocalDate.of(2026, 6, 30));
        sep.setReason("Personal");

        repository.save(sep);

        List<EmployeeSeparation> result = repository.findByUserId(10L, PageRequest.of(0, 10)).getContent();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEmployeeNumber()).isEqualTo("EMP-001");
    }
}