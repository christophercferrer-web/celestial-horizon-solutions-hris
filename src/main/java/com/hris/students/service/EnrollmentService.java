package com.hris.students.service;

import com.hris.governance.entity.SystemConfiguration;
import com.hris.governance.repository.SystemConfigurationRepository;
import com.hris.students.entity.EnrollmentStatus;
import com.hris.students.entity.Student;
import com.hris.students.repository.StudentRepository;
import org.springframework.stereotype.Service;

@Service
public class EnrollmentService {

    private final StudentRepository studentRepository;
    private final SystemConfigurationRepository configurationRepository;

    EnrollmentService(StudentRepository studentRepository, SystemConfigurationRepository configurationRepository) {
        this.studentRepository = studentRepository;
        this.configurationRepository = configurationRepository;
    }

    public String enroll(Student student, String userKey) {
        if (studentRepository.existsByLrn(student.getLrn())) {
            return "Student with this LRN already exists";
        }

        student.setStatus(EnrollmentStatus.CREATED);
        student.setUserKey(userKey);
        configurationRepository.findById(1L)
                .map(SystemConfiguration::getSchoolYear)
                .filter(schoolYear -> schoolYear != null && !schoolYear.isBlank())
                .ifPresent(student::setSchoolYear);

        studentRepository.save(student);
        return "Enrollment successful";
    }

}