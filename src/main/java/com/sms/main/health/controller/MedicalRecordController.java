package com.sms.main.health.controller;

import com.sms.main.health.entity.MedicalRecord;
import com.sms.main.health.service.MedicalRecordService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    MedicalRecordController(MedicalRecordService medicalRecordService) {
        this.medicalRecordService = medicalRecordService;
    }

    // POST initial record
    @PostMapping("/student/{studentNumber}")
    public MedicalRecord createInitialMedicalRecord(@PathVariable String studentNumber) {
        return medicalRecordService.createInitialRecord(studentNumber);
    }

    // GET medical record by studentNumber
    @GetMapping("/student/{studentNumber}")
    public MedicalRecord getMedicalRecordByStudentNumber(@PathVariable String studentNumber) {
        return medicalRecordService.getByStudentNumber(studentNumber);
    }

    // UPDATE medical record by studentNumber
    @PutMapping("/student/{studentNumber}")
    public MedicalRecord updateMedicalRecordByStudentNumber(
            @PathVariable String studentNumber,
            @RequestBody MedicalRecord updatedRecord) {
        return medicalRecordService.updateByStudentNumber(studentNumber, updatedRecord);
    }

}