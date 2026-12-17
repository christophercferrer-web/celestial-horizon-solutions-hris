package com.hris.people.repository;

import com.hris.people.entity.SubstitutionLate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class SubstitutionLateRepositoryTest {

    @Autowired
    private SubstitutionLateRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    @Test
    void testFindByYearAndMonth() {
        SubstitutionLate sub = new SubstitutionLate();
        sub.setUserId(1L);
        sub.setYear(2026);
        sub.setMonth(8);

        repository.save(sub);

        List<SubstitutionLate> result = repository.findByYearAndMonth(2026, 8);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getYear()).isEqualTo(2026);
    }

    @Test
    void testFindByUserIdAndYearAndMonth() {
        SubstitutionLate sub = new SubstitutionLate();
        sub.setUserId(1L);
        sub.setYear(2026);
        sub.setMonth(8);

        repository.save(sub);

        Optional<SubstitutionLate> result = repository.findByUserIdAndYearAndMonth(1L, 2026, 8);

        assertThat(result).isPresent();
        assertThat(result.get().getUserId()).isEqualTo(1L);
    }

    @Test
    void testFindByUserIdOrderByYearDescMonthDesc() {
        SubstitutionLate sub = new SubstitutionLate();
        sub.setUserId(1L);
        sub.setYear(2026);
        sub.setMonth(8);

        repository.save(sub);

        List<SubstitutionLate> result = repository.findByUserIdOrderByYearDescMonthDesc(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUserId()).isEqualTo(1L);
    }
    
}
