package com.sms.main.people.repository;

import com.sms.main.people.entity.JobPosition;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class JobPositionRepositoryTest {

    @Autowired
    private JobPositionRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    @Test
    void testFindByIsActive() {
        JobPosition active = new JobPosition();
        active.setPositionCode("TEACH");
        active.setPositionTitle("Teacher");
        active.setIsActive(true);
        JobPosition inactive = new JobPosition();
        inactive.setPositionCode("RETIRED");
        inactive.setPositionTitle("Retired");
        inactive.setIsActive(false);

        repository.save(active);
        repository.save(inactive);

        List<JobPosition> result = repository.findByIsActive(true, org.springframework.data.domain.PageRequest.of(0, 10)).getContent();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPositionCode()).isEqualTo("TEACH");
    }
}