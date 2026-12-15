package com.sms.main.students.service;

import com.sms.main.academics.entity.Grade;
import com.sms.main.academics.entity.Level;
import com.sms.main.finance.repository.StudentFeeRepository;
import com.sms.main.governance.entity.User;
import com.sms.main.governance.repository.UserRepository;
import com.sms.main.health.service.MedicalRecordService;
import com.sms.main.shared.service.EmailService;
import com.sms.main.students.dto.StudentQuarterDTO;
import com.sms.main.students.entity.EnrollmentStatus;
import com.sms.main.students.entity.Student;
import com.sms.main.students.repository.StudentRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import io.micrometer.common.lang.NonNull;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    private final StudentFeeRepository studentFeeRepository;
    
    private final UserRepository userRepository;
    
    private final EmailService emailService;

    private final MedicalRecordService medicalRecordService;

    @Value("${mail.enabled:true}") boolean enableEmail;

    StudentService(
        StudentRepository studentRepository, 
        StudentFeeRepository studentFeeRepository, 
        UserRepository userRepository, 
        EmailService emailService, 
        MedicalRecordService medicalRecordService
    ) {
        this.studentRepository = studentRepository;
        this.studentFeeRepository = studentFeeRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.medicalRecordService = medicalRecordService;
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id).orElse(null);
    }

    public Page<Student> getAllStudents(@NonNull Pageable pageable) {
        return studentRepository.findAll(pageable);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Page<Student> getStudentsByName(String studentName, Pageable pageable) {
        return studentRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(studentName, studentName, pageable);
    }
    
    public Page<Student> getStudentsByUserKey(String userKey, Pageable pageable) {
        return studentRepository.findByUserKey(userKey, pageable);
    }

    public Optional<Student> getStudentsByStudentNumber(String studentNumber) {
        return studentRepository.findByStudentNumber(studentNumber);
    }

    public Page<Student> getStudentsByUserKeyAndName(String userKey, String studentName, Pageable pageable) {
        return studentRepository.findByUserKeyAndName(userKey, studentName, pageable);
    }

    public Page<Student> getStudentsByUserKeyAndLevel(String userKey, String level, Pageable pageable) {
        return studentRepository.findByUserKeyAndLevel(userKey, toDisplayString(level), pageable);
    }

    public Page<Student> getStudentsByUserKeyAndLevelAndName(String userKey, String level, String studentName, Pageable pageable) {
        return studentRepository.findByUserKeyAndLevelAndName(userKey, toDisplayString(level), studentName, pageable);
    }

    public Page<Student> getStudentsByLevelAndSection(String level, String section, Pageable pageable) {
        return studentRepository.findByLevelIgnoreCaseAndSectionIgnoreCase(toDisplayString(level), section, pageable);
    }

    public Page<Student> getStudentsByLevel(String level, Pageable pageable) {
        return studentRepository.findByLevelIgnoreCase(toDisplayString(level), pageable);
    }

    public Page<Student> getStudentsByLevelAndName(String level, String studentName, Pageable pageable) {
        return studentRepository.findByLevelAndName(toDisplayString(level), studentName, pageable);
    }

    /**
     * Enrollment listing scoped to a single school year.
     *
     * <p>Every scope argument is optional and null drops its predicate. {@code userKey}
     * is what keeps guardian and student roles restricted to their own children, so
     * callers must pass the signed-in user key for those roles and null for staff.
     */
    public Page<Student> getStudentsBySchoolYear(String userKey, String level, String section,
                                                 String studentName, String schoolYear,
                                                 Pageable pageable) {
        return studentRepository.findBySchoolYearFilters(
                blankToNull(userKey),
                blankToNull(level) == null ? null : toDisplayString(level),
                blankToNull(section),
                blankToNull(studentName),
                blankToNull(schoolYear),
                pageable);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public Page<Student> getStudentsByLevelSectionAndName(String level, String section, String studentName, Pageable pageable) {
        return studentRepository.findByLevelAndSectionAndFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                toDisplayString(level), section, studentName, studentName, pageable);
    }

    public static String toDisplayString(String level) {
        if (level == null || level.isEmpty()) {
            return "";
        }

        // Only split if it starts with "GRADE"
        if (level.toUpperCase().startsWith("GRADE")) {
            String[] parts = level.split("_", 2); // split into 2 parts only
            if (parts.length == 2) {
                // Capitalize "Grade" and add space before number
                return parts[0].substring(0,1).toUpperCase() 
                    + parts[0].substring(1).toLowerCase() 
                    + " " + parts[1];
            }
        }

        // Otherwise, just return the original string with proper capitalization
        return level.substring(0,1).toUpperCase() + level.substring(1).toLowerCase();
    }

    public List<Student> getStudentsByUserKey(String userKey) {
        return studentRepository.findByUserKey(userKey);
    }

    public List<String> getDistinctLevelsByUserKey(String userKey) {
        return studentRepository.findDistinctLevelsByUserKey(userKey);
    }
    
    public Student activateStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Case 1: Student already has a number → just update status
        if (student.getStudentNumber() != null && !student.getStudentNumber().isEmpty()) {
            student.setStatus(EnrollmentStatus.ENROLLED);
            return studentRepository.save(student);
        }

        // Case 2: No student number yet → run full activation flow
        String studentNumber = generateStudentNumber();
        student.setStudentNumber(studentNumber);
        student.setStatus(EnrollmentStatus.ENROLLED);

        // Create initial medical record only once
        medicalRecordService.createInitialRecord(studentNumber);

        Student updated = studentRepository.save(student);

        // Update fee record if exists
        studentFeeRepository.findByLrn(student.getLrn())
            .ifPresent(fee -> {
                fee.setStudentNumber(updated.getStudentNumber());
                fee.setStudentName(updated.getFirstName() + " " + updated.getLastName());
                fee.setAddress(updated.getAddress());
                fee.setSection(updated.getSection());
                studentFeeRepository.save(fee);
            });

        // Notify user only on first activation
        User user = userRepository.findByUserKey(student.getUserKey())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String subject = "Enrollment Confirmation";
        String body = "Dear " + user.getFirstName() + " " + user.getLastName() + ",\n\n"
                + "We are pleased to inform you that your student "
                + student.getFirstName() + " " + student.getLastName()
                + " (LRN: " + student.getLrn() + ") is now officially ENROLLED.\n\n"
                + "School Year: " + student.getSchoolYear() + "\n"
                + "Level: " + student.getLevel() + "\n\n"
                + "Student Number: " + student.getStudentNumber() + "\n\n"
                + "Welcome aboard!";

        if (enableEmail) {
            emailService.sendEmail(user.getEmail(), null, subject, body);
        }

        return updated;
    }

    public Student deactivateStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (student.getStatus() != EnrollmentStatus.ENROLLED) {
            throw new RuntimeException("Only ENROLLED students can be deactivated");
        }

        student.setStatus(EnrollmentStatus.CREATED);

        return studentRepository.save(student);
    }

    private String generateStudentNumber() {

        int year = LocalDate.now().getYear() % 100;

        String prefix = String.valueOf(year);

        String lastNumber = studentRepository.findLastStudentNumber(prefix);

        int nextNumber = 1;

        if (lastNumber != null) {
            String numberPart = lastNumber.substring(2);
            nextNumber = Integer.parseInt(numberPart) + 1;
        }

        return prefix + String.format("%03d", nextNumber);
    }

    public String getStudentNameByNumber(String studentNumber) {
        Student student = studentRepository.findByStudentNumber(studentNumber)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return student.getFirstName() + " " + student.getLastName();
    }

    public String getStudentNameByNumber(String studentNumber, String userKey) {
        Student student = studentRepository.findByStudentNumberAndUserKey(studentNumber, userKey)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return student.getFirstName() + " " + student.getLastName();
    }

    public String getStudentNameByLrn(String lrn) {
        Student student = studentRepository.findByLrn(lrn)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Student not found"));

        return student.getFirstName() + " " + student.getLastName();
    }

    public String getStudentNameByLrn(String lrn, String userKey) {
        Student student = studentRepository.findByLrnAndUserKey(lrn, userKey)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Student not found"));

        return student.getFirstName() + " " + student.getLastName();
    }

    public Student getStudentByLrn(String lrn) {
        return studentRepository.findByLrn(lrn)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Student not found"));
    }

    public Student getStudentByLrn(String lrn, String userKey) {
        return studentRepository.findByLrnAndUserKey(lrn, userKey)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Student not found"));
    }

    public Student getStudentProfileByStudentNumber(String studentNumber) {
        Student student = studentRepository.findByStudentNumber(studentNumber)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return student;
    }

    public Student getStudentProfileByStudentNumber(String studentNumber, String userKey) {
        Student student = studentRepository.findByStudentNumberAndUserKey(studentNumber, userKey)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return student;
    }

    @SuppressWarnings("null")
    public Student updateStudentProfile(String studentNumber, Student updatedStudent) {
        Student existing = studentRepository.findByStudentNumber(studentNumber)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        applyUpdates(existing, updatedStudent);
        return studentRepository.save(existing);
    }

    @SuppressWarnings("null")
    public Student updateStudentProfile(String studentNumber, Student updatedStudent, String userKey) {
        Student existing = studentRepository.findByStudentNumberAndUserKey(studentNumber, userKey)
                .orElseThrow(() -> new RuntimeException("Student not found or not authorized"));
        applyUpdates(existing, updatedStudent);
        return studentRepository.save(existing);
    }

    /** Common update logic */
    private void applyUpdates(Student existing, Student updatedStudent) {
        existing.setFirstName(updatedStudent.getFirstName());
        existing.setMiddleName(updatedStudent.getMiddleName());
        existing.setLastName(updatedStudent.getLastName());
        if (updatedStudent.getImagePath() != null && !updatedStudent.getImagePath().isBlank()) {
            existing.setImagePath(updatedStudent.getImagePath());
        }
        existing.setBirthDate(updatedStudent.getBirthDate());
        existing.setBirthPlace(updatedStudent.getBirthPlace());
        existing.setGender(updatedStudent.getGender());
        existing.setCitizenship(updatedStudent.getCitizenship());
        existing.setReligion(updatedStudent.getReligion());
        existing.setAddress(updatedStudent.getAddress());
        existing.setAboutMe(updatedStudent.getAboutMe());

        existing.setFathersName(updatedStudent.getFathersName());
        existing.setMothersName(updatedStudent.getMothersName());
        existing.setGuardianName(updatedStudent.getGuardianName());
        existing.setGuardianContact(updatedStudent.getGuardianContact());

        existing.setLevel(updatedStudent.getLevel());
        if (updatedStudent.getSection() != null) {
            existing.setSection(updatedStudent.getSection());
        }
        if (updatedStudent.getSchoolYear() != null) {
            existing.setSchoolYear(updatedStudent.getSchoolYear());
        }
        existing.setSchoolLastAttended(updatedStudent.getSchoolLastAttended());

        existing.setNewStudent(updatedStudent.isNewStudent());
        existing.setReturningStudent(updatedStudent.isReturningStudent());
    }

    @Transactional
    public Student updateQuarters(Long id, StudentQuarterDTO dto) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Defensive null checks if needed
        if (dto.getEnableQ1() != null) student.setEnableQ1(dto.getEnableQ1());
        if (dto.getEnableQ2() != null) student.setEnableQ2(dto.getEnableQ2());
        if (dto.getEnableQ3() != null) student.setEnableQ3(dto.getEnableQ3());
        if (dto.getEnableQ4() != null) student.setEnableQ4(dto.getEnableQ4());

        return studentRepository.save(student);
    }

    @SuppressWarnings("null")
    @Transactional
    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }

}