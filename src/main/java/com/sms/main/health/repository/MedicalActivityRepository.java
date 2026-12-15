package com.sms.main.health.repository;

import com.sms.main.health.entity.MedicalActivity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicalActivityRepository extends JpaRepository<MedicalActivity, Long> {
    List<MedicalActivity> findByStudentMedicalRecordIdOrderByActivityDateDesc(Long recordId);
}