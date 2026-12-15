package com.sms.main.governance.service;

import com.sms.main.governance.entity.SystemConfiguration;
import com.sms.main.governance.repository.SystemConfigurationRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SystemConfigurationService {

    private final SystemConfigurationRepository repository;

    public SystemConfigurationService(SystemConfigurationRepository repository) {
        this.repository = repository;
    }

    public SystemConfiguration getConfiguration(Long id) {
        return repository.findById(id).orElse(null);
    }

    public SystemConfiguration saveConfiguration(SystemConfiguration config) {
        return repository.save(config);
    }

    public SystemConfiguration updateConfiguration(Long id, SystemConfiguration newConfig) {
        Optional<SystemConfiguration> existing = repository.findById(id);
        if (existing.isPresent()) {
            SystemConfiguration config = existing.get();
            config.setSchoolYear(newConfig.getSchoolYear());
            config.setGradingQ1(newConfig.isGradingQ1());
            config.setGradingQ2(newConfig.isGradingQ2());
            config.setGradingQ3(newConfig.isGradingQ3());
            config.setGradingQ4(newConfig.isGradingQ4());
            config.setEnrollmentOpen(newConfig.isEnrollmentOpen());
            config.setParentPortalEnabled(newConfig.isParentPortalEnabled());
            config.setMaintenanceMode(newConfig.isMaintenanceMode());
            config.setAutoPayrollDeduction(newConfig.isAutoPayrollDeduction());
            return repository.save(config);
        }
        return null;
    }
    
}