package com.hris.governance.repository;

import com.hris.governance.entity.SystemConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class SystemConfigurationRepositoryTest {

    @Autowired
    private SystemConfigurationRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    @Test
    void testSaveAndFindById() {
        SystemConfiguration config = new SystemConfiguration();
        config.setSchoolYear("2026-2027");
        config.setEnrollmentOpen(true);

        SystemConfiguration saved = repository.save(config);

        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId())).isPresent();
        assertThat(repository.findById(saved.getId()).get().getSchoolYear()).isEqualTo("2026-2027");
    }
}
