package com.sms.main.health.service;

import com.sms.main.health.entity.MedicalActivity;
import com.sms.main.health.repository.MedicalActivityRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@SuppressWarnings("null")
public class MedicalActivityService {

    private final MedicalActivityRepository repository;

    public MedicalActivityService(MedicalActivityRepository repository) {
        this.repository = repository;
    }

    public List<MedicalActivity> getActivitiesByRecord(Long recordId) {
        return repository.findByStudentMedicalRecordIdOrderByActivityDateDesc(recordId);
    }

    public MedicalActivity saveActivity(MedicalActivity activity) {
        return repository.save(activity);
    }

    public void deleteActivity(Long id) {
        repository.deleteById(id);
    }

}