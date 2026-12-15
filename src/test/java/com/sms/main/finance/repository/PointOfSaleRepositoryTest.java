package com.sms.main.finance.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class PointOfSaleRepositoryTest {

    @Autowired
    private PointOfSaleRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }
}