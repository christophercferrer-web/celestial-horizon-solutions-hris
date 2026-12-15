package com.sms.main.health.controller;

import com.sms.main.health.entity.MedicalActivity;
import com.sms.main.health.service.MedicalActivityService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medical-activities")
public class MedicalActivityController {

    private final MedicalActivityService service;

    public MedicalActivityController(MedicalActivityService service) {
        this.service = service;
    }

    @GetMapping("/record/{recordId}")
    public List<MedicalActivity> getActivitiesByRecord(@PathVariable Long recordId) {
        return service.getActivitiesByRecord(recordId);
    }

    @PostMapping
    public MedicalActivity createActivity(@RequestBody MedicalActivity activity) {
        return service.saveActivity(activity);
    }

    @DeleteMapping("/{id}")
    public void deleteActivity(@PathVariable Long id) {
        service.deleteActivity(id);
    }
    
}