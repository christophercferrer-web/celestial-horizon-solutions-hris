package com.sms.main.people.repository;

import com.sms.main.people.entity.EmployeeDetails;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class EmployeeDetailsRepositoryTest {

    @Autowired
    private EmployeeDetailsRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    @Test
    void testFindByUserId() {
        EmployeeDetails details = new EmployeeDetails();
        details.setUserId(10L);
        details.setSssNumber("123-4567");

        repository.save(details);

        Optional<EmployeeDetails> result = repository.findByUserId(10L);

        assertThat(result).isPresent();
        assertThat(result.get().getSssNumber()).isEqualTo("123-4567");
    }
}