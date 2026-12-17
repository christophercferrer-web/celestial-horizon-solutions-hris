package com.hris.health.repository;

import com.hris.health.entity.MedicalActivity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicalActivityRepository extends JpaRepository<MedicalActivity, Long> {
    List<MedicalActivity> findByStudentMedicalRecordIdOrderByActivityDateDesc(Long recordId);

}