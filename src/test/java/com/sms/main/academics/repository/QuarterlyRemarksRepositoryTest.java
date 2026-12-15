package com.sms.main.academics.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class QuarterlyRemarksRepositoryTest {

    @Autowired
    private QuarterlyRemarksRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }
}