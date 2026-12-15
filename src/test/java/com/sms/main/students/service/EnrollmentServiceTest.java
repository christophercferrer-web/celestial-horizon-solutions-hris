package com.sms.main.students.service;

import com.sms.main.governance.entity.SystemConfiguration;
import com.sms.main.governance.repository.SystemConfigurationRepository;
import com.sms.main.students.entity.EnrollmentStatus;
import com.sms.main.students.entity.Student;
import com.sms.main.students.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class EnrollmentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private SystemConfigurationRepository configurationRepository;

    @InjectMocks
    private EnrollmentService enrollmentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private Student createStudent(String lrn, String firstName) {
        Student s = new Student();
        s.setLrn(lrn);
        s.setFirstName(firstName);
        return s;
    }

    @Test
    void testEnrollStudentAlreadyExists() {
        Student student = createStudent("LRN001", "Alice");

        when(studentRepository.existsByLrn("LRN001")).thenReturn(true);

        String result = enrollmentService.enroll(student, "user123");

        assertThat(result).isEqualTo("Student with this LRN already exists");
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void testEnrollNewStudent() {
        Student student = createStudent("LRN002", "Bob");
        SystemConfiguration configuration = new SystemConfiguration();
        configuration.setSchoolYear("2027-2028");

        when(studentRepository.existsByLrn("LRN002")).thenReturn(false);
        when(configurationRepository.findById(1L)).thenReturn(Optional.of(configuration));

        String result = enrollmentService.enroll(student, "user456");

        assertThat(result).isEqualTo("Enrollment successful");
        assertThat(student.getStatus()).isEqualTo(EnrollmentStatus.CREATED);
        assertThat(student.getUserKey()).isEqualTo("user456");
        assertThat(student.getSchoolYear()).isEqualTo("2027-2028");
        verify(studentRepository).save(student);
    }
    
}
