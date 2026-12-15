package com.sms.main.students.service;

import com.sms.main.governance.entity.SystemConfiguration;
import com.sms.main.governance.repository.SystemConfigurationRepository;
import com.sms.main.students.entity.EnrollmentStatus;
import com.sms.main.students.entity.Student;
import com.sms.main.students.repository.StudentRepository;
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
