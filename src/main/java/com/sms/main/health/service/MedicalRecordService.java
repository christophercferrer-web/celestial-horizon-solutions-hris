package com.sms.main.health.service;

import com.sms.main.health.entity.MedicalRecord;
import com.sms.main.health.repository.MedicalRecordRepository;
import org.springframework.stereotype.Service;

@Service
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;

    MedicalRecordService(MedicalRecordRepository medicalRecordRepository) {
        this.medicalRecordRepository = medicalRecordRepository;
    }

    // GET by studentNumber
    public MedicalRecord getByStudentNumber(String studentNumber) {
        return medicalRecordRepository.findByStudentNumber(studentNumber)
                .orElseThrow(() -> new RuntimeException("Medical record not found for studentNumber: " + studentNumber));
    }

    // UPDATE by studentNumber
    public MedicalRecord updateByStudentNumber(String studentNumber, MedicalRecord updatedRecord) {
        MedicalRecord existing = medicalRecordRepository.findByStudentNumber(studentNumber)
                .orElseThrow(() -> new RuntimeException("Medical record not found for studentNumber: " + studentNumber));

        // Update fields
        existing.setBloodType(updatedRecord.getBloodType());
        existing.setPresentIllness(updatedRecord.getPresentIllness());
        existing.setPresentMedication(updatedRecord.getPresentMedication());

        // Immunizations
        existing.setBcg(updatedRecord.isBcg());
        existing.setDpt(updatedRecord.isDpt());
        existing.setMeasles(updatedRecord.isMeasles());
        existing.setOralPolio(updatedRecord.isOralPolio());
        existing.setHepatitisA(updatedRecord.isHepatitisA());
        existing.setHepatitisB(updatedRecord.isHepatitisB());
        existing.setPneumonia(updatedRecord.isPneumonia());
        existing.setFlu(updatedRecord.isFlu());
        existing.setCovid19firstDose(updatedRecord.isCovid19firstDose());
        existing.setCovid19secondDose(updatedRecord.isCovid19secondDose());
        existing.setCovid19thirdDose(updatedRecord.isCovid19thirdDose());
        existing.setOthers(updatedRecord.isOthers());
        existing.setOthersDetails(updatedRecord.getOthersDetails());

        // Allergies
        existing.setFoodAllergic(updatedRecord.isFoodAllergic());
        existing.setFoodAllergies(updatedRecord.getFoodAllergies());
        existing.setMedicineAllergic(updatedRecord.isMedicineAllergic());
        existing.setMedicineAllergies(updatedRecord.getMedicineAllergies());
        existing.setAsthma(updatedRecord.isAsthma());
        existing.setUti(updatedRecord.isUti());
        existing.setNoseBleeding(updatedRecord.isNoseBleeding());
        existing.setFainting(updatedRecord.isFainting());
        existing.setBloodDisorder(updatedRecord.isBloodDisorder());
        existing.setEpilepsy(updatedRecord.isEpilepsy());
        existing.setConvulsion(updatedRecord.isConvulsion());
        existing.setEyeSightProblem(updatedRecord.isEyeSightProblem());
        existing.setHeadacheMigraine(updatedRecord.isHeadacheMigraine());
        existing.setHeartDisease(updatedRecord.isHeartDisease());
        existing.setMenstrualProblem(updatedRecord.isMenstrualProblem());

        // Medicines
        existing.setTempraSyrup(updatedRecord.isTempraSyrup());
        existing.setBiogesicSyrup(updatedRecord.isBiogesicSyrup());
        existing.setCetrrizineSyrup(updatedRecord.isCetrrizineSyrup());
        existing.setGuaifenesinSyrup(updatedRecord.isGuaifenesinSyrup());
        existing.setSalbutamolSyrup(updatedRecord.isSalbutamolSyrup());
        existing.setBuscopanTablet(updatedRecord.isBuscopanTablet());
        existing.setKremilsTablet(updatedRecord.isKremilsTablet());
        existing.setBonamineTablet(updatedRecord.isBonamineTablet());
        existing.setBetadineSolution(updatedRecord.isBetadineSolution());
        existing.setVicksVaporub(updatedRecord.isVicksVaporub());
        existing.setOmegaPainKiller(updatedRecord.isOmegaPainKiller());
        existing.setCalmoseptineOintment(updatedRecord.isCalmoseptineOintment());
        existing.setVisineEyeDrop(updatedRecord.isVisineEyeDrop());
        existing.setEyeMoEyeDrop(updatedRecord.isEyeMoEyeDrop());

        return medicalRecordRepository.save(existing);
    }

    // Create initial record (or return existing if already present)
    public MedicalRecord createInitialRecord(String studentNumber) {
        return medicalRecordRepository.findByStudentNumber(studentNumber)
                .orElseGet(() -> {
                    MedicalRecord record = new MedicalRecord();
                    record.setStudentNumber(studentNumber);

                    // Initialize all strings to blank
                    record.setBloodType("");
                    record.setPresentIllness("");
                    record.setPresentMedication("");
                    record.setOthersDetails("");
                    record.setFoodAllergies("");
                    record.setMedicineAllergies("");

                    // Explicitly set all booleans to false (optional, defaults to false anyway)
                    record.setBcg(false);
                    record.setDpt(false);
                    record.setMeasles(false);
                    record.setOralPolio(false);
                    record.setHepatitisA(false);
                    record.setHepatitisB(false);
                    record.setPneumonia(false);
                    record.setFlu(false);
                    record.setCovid19firstDose(false);
                    record.setCovid19secondDose(false);
                    record.setCovid19thirdDose(false);
                    record.setOthers(false);

                    record.setFoodAllergic(false);
                    record.setMedicineAllergic(false);
                    record.setAsthma(false);
                    record.setUti(false);
                    record.setNoseBleeding(false);
                    record.setFainting(false);
                    record.setBloodDisorder(false);
                    record.setEpilepsy(false);
                    record.setConvulsion(false);
                    record.setEyeSightProblem(false);
                    record.setHeadacheMigraine(false);
                    record.setHeartDisease(false);
                    record.setMenstrualProblem(false);

                    record.setTempraSyrup(false);
                    record.setBiogesicSyrup(false);
                    record.setCetrrizineSyrup(false);
                    record.setGuaifenesinSyrup(false);
                    record.setSalbutamolSyrup(false);
                    record.setBuscopanTablet(false);
                    record.setKremilsTablet(false);
                    record.setBonamineTablet(false);
                    record.setBetadineSolution(false);
                    record.setVicksVaporub(false);
                    record.setOmegaPainKiller(false);
                    record.setCalmoseptineOintment(false);
                    record.setVisineEyeDrop(false);
                    record.setEyeMoEyeDrop(false);

                    return medicalRecordRepository.save(record);
                });
    }

}