package com.sms.main.students.service;

import com.sms.main.academics.entity.Grade;
import com.sms.main.finance.entity.StudentFee;
import com.sms.main.finance.repository.StudentFeeRepository;
import com.sms.main.governance.entity.Roles;
import com.sms.main.governance.entity.User;
import com.sms.main.governance.repository.UserRepository;
import com.sms.main.health.service.MedicalRecordService;
import com.sms.main.shared.service.EmailService;
import com.sms.main.students.entity.EnrollmentStatus;
import com.sms.main.students.entity.Student;
import com.sms.main.students.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private StudentFeeRepository studentFeeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private StudentService studentService;

    @Mock
    private MedicalRecordService medicalRecordService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        studentService.enableEmail = false; // disable email sending in tests
    }

    private Student createStudent(Long id, String lrn, String userKey, EnrollmentStatus status) {
        Student s = new Student();
        s.setId(id);
        s.setLrn(lrn);
        s.setFirstName("Alice");
        s.setLastName("Smith");
        s.setLevel("Grade 1");
        s.setSchoolYear("2026-2027");
        s.setUserKey(userKey);
        s.setStatus(status);
        return s;
    }

    private User createUser(String userKey, String email, String firstName, String lastName) {
        User u = new User();
        u.setUserKey(userKey);
        u.setEmail(email);
        u.setFirstName(firstName);
        u.setLastName(lastName);
        u.setRole(Roles.GUARDIAN);
        return u;
    }

    @Test
    void testActivateStudentSuccess() {
        Student student = createStudent(1L, "LRN001", "user123", EnrollmentStatus.CREATED);
        student.setSection("COLLINS");
        User user = createUser("user123", "parent@example.com", "Parent", "Name");
        StudentFee fee = new StudentFee();
        fee.setLrn("LRN001");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.findLastStudentNumber(anyString())).thenReturn(null);
        when(studentRepository.save(student)).thenReturn(student);
        when(userRepository.findByUserKey("user123")).thenReturn(Optional.of(user));
        when(studentFeeRepository.findByLrn("LRN001")).thenReturn(Optional.of(fee));

        Student updated = studentService.activateStudent(1L);

        assertThat(updated.getStatus()).isEqualTo(EnrollmentStatus.ENROLLED);
        assertThat(updated.getStudentNumber()).isNotNull();
        assertThat(updated.getStudentNumber()).matches("\\d{2}\\d{3}");
        assertThat(fee.getSection()).isEqualTo("COLLINS");

        verify(studentRepository).save(student);
        verify(userRepository).findByUserKey("user123");
        verify(studentFeeRepository).findByLrn("LRN001");
        verify(emailService, never()).sendEmail(anyString(), any(), any(), any());
    }

    @Test
    void testActivateStudentNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class,
                () -> studentService.activateStudent(99L));
    }

    @Test
    void testActivateStudentUserNotFound() {
        Student student = createStudent(2L, "LRN002", "userABC", EnrollmentStatus.CREATED);

        when(studentRepository.findById(2L)).thenReturn(Optional.of(student));
        when(studentRepository.findLastStudentNumber(anyString())).thenReturn("26001");
        when(studentRepository.save(student)).thenReturn(student);
        when(userRepository.findByUserKey("userABC")).thenReturn(Optional.empty());

        org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class,
                () -> studentService.activateStudent(2L));
    }

    @Test
    void updateStudentProfilePreservesAcademicAssignmentWhenFieldsAreOmitted() {
        Student existing = createStudent(3L, "LRN003", "guardian123", EnrollmentStatus.ENROLLED);
        existing.setStudentNumber("SN003");
        existing.setSection("RAINBOW");

        Student update = new Student();
        update.setFirstName("Updated");
        update.setLastName("Student");
        update.setLevel("Grade 1");

        when(studentRepository.findByStudentNumberAndUserKey("SN003", "guardian123"))
                .thenReturn(Optional.of(existing));
        when(studentRepository.save(existing)).thenReturn(existing);

        Student result = studentService.updateStudentProfile("SN003", update, "guardian123");

        assertThat(result.getSection()).isEqualTo("RAINBOW");
        assertThat(result.getSchoolYear()).isEqualTo("2026-2027");
        verify(studentRepository).save(existing);
    }
    
}