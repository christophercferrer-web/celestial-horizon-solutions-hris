package com.sms.main.people.repository;

import com.sms.main.people.entity.TrainingRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class TrainingRecordRepositoryTest {

    @Autowired
    private TrainingRecordRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    @Test
    void testFindByUserId() {
        TrainingRecord record = new TrainingRecord();
        record.setUserId(10L);
        record.setEmployeeNumber("EMP-001");
        record.setTrainingName("First Aid");
        record.setStartDate(LocalDate.of(2026, 1, 10));
        record.setEndDate(LocalDate.of(2026, 1, 12));

        repository.save(record);

        List<TrainingRecord> result = repository.findByUserId(10L, PageRequest.of(0, 10)).getContent();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEmployeeNumber()).isEqualTo("EMP-001");
    }
}