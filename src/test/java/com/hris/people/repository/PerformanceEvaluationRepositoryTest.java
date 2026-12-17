package com.hris.people.repository;

import com.hris.people.entity.PerformanceEvaluation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class PerformanceEvaluationRepositoryTest {

    @Autowired
    private PerformanceEvaluationRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    @Test
    void testFindByUserId() {
        PerformanceEvaluation eval = new PerformanceEvaluation();
        eval.setUserId(1L);

        repository.save(eval);

        Page<PerformanceEvaluation> result = repository.findByUserId(1L, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getUserId()).isEqualTo(1L);
    }
    
}