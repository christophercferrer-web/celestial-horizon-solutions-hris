package com.sms.main.governance.controller;

import com.sms.main.governance.entity.SystemConfiguration;
import com.sms.main.governance.service.SystemConfigurationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/configuration")
public class SystemConfigurationController {

    private final SystemConfigurationService service;

    public SystemConfigurationController(SystemConfigurationService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public ResponseEntity<SystemConfiguration> getConfiguration(@PathVariable Long id) {
        SystemConfiguration configuration = service.getConfiguration(id);
        return configuration == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(configuration);
    }

    @PostMapping
    public SystemConfiguration createConfiguration(@RequestBody SystemConfiguration config) {
        return service.saveConfiguration(config);
    }

    @PutMapping("/{id}")
    public SystemConfiguration updateConfiguration(@PathVariable Long id, @RequestBody SystemConfiguration config) {
        return service.updateConfiguration(id, config);
    }
    
}
