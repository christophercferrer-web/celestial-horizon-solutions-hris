package com.hris.governance.service;

import com.hris.governance.entity.SystemConfiguration;
import com.hris.governance.repository.SystemConfigurationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SystemConfigurationServiceTest {

    @Mock
    private SystemConfigurationRepository repository;

    @InjectMocks
    private SystemConfigurationService service;

    private SystemConfiguration sampleConfig;

    @BeforeEach
    void setUp() {
        sampleConfig = new SystemConfiguration();
        sampleConfig.setId(1L);
        sampleConfig.setSchoolYear("2026-2027");
        sampleConfig.setGradingQ1(true);
        sampleConfig.setEnrollmentOpen(true);
    }

    @Test
    void testGetConfigurationFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleConfig));

        SystemConfiguration result = service.getConfiguration(1L);

        assertThat(result).isNotNull();
        assertThat(result.getSchoolYear()).isEqualTo("2026-2027");
    }

    @Test
    void testGetConfigurationNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        SystemConfiguration result = service.getConfiguration(99L);

        assertThat(result).isNull();
    }

    @Test
    void testSaveConfiguration() {
        when(repository.save(any(SystemConfiguration.class))).thenReturn(sampleConfig);

        SystemConfiguration result = service.saveConfiguration(sampleConfig);

        assertThat(result).isNotNull();
        assertThat(result.getSchoolYear()).isEqualTo("2026-2027");
        verify(repository).save(sampleConfig);
    }

    @Test
    void testUpdateConfigurationFound() {
        SystemConfiguration updated = new SystemConfiguration();
        updated.setSchoolYear("2027-2028");
        updated.setEnrollmentOpen(false);

        when(repository.findById(1L)).thenReturn(Optional.of(sampleConfig));
        when(repository.save(any(SystemConfiguration.class))).thenAnswer(inv -> {
            SystemConfiguration c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        SystemConfiguration result = service.updateConfiguration(1L, updated);

        assertThat(result).isNotNull();
        assertThat(result.getSchoolYear()).isEqualTo("2027-2028");
        assertThat(result.isEnrollmentOpen()).isFalse();
    }

    @Test
    void testUpdateConfigurationNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        SystemConfiguration result = service.updateConfiguration(99L, new SystemConfiguration());

        assertThat(result).isNull();
    }

}