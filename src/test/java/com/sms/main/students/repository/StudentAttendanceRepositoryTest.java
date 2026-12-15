package com.sms.main.students.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class StudentAttendanceRepositoryTest {

    @Autowired
    private StudentAttendanceRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }
}
