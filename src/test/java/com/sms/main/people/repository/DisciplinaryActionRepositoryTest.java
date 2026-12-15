package com.sms.main.people.repository;

import com.sms.main.people.entity.DisciplinaryAction;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class DisciplinaryActionRepositoryTest {

    @Autowired
    private DisciplinaryActionRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    @Test
    void testFindByUserId() {
        DisciplinaryAction action = new DisciplinaryAction();
        action.setUserId(10L);
        action.setEmployeeNumber("EMP-001");
        action.setActionType("Written Warning");
        action.setActionDate(LocalDate.of(2026, 1, 15));
        action.setReason("Tardiness");

        repository.save(action);

        List<DisciplinaryAction> result = repository.findByUserId(10L, PageRequest.of(0, 10)).getContent();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEmployeeNumber()).isEqualTo("EMP-001");
    }
}