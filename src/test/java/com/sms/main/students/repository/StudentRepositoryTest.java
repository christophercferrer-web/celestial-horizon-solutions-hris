package com.sms.main.students.repository;

import com.sms.main.academics.entity.Grade;
import com.sms.main.governance.entity.User;
import com.sms.main.students.entity.EnrollmentStatus;
import com.sms.main.students.entity.Student;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    private Student createStudent(String lrn, String studentNumber, String level, String userKey, EnrollmentStatus status) {
        Student s = new Student();
        s.setLrn(lrn);
        s.setStudentNumber(studentNumber);
        s.setFirstName("Test");
        s.setLastName("User");
        s.setBirthDate(LocalDate.of(2010, 1, 1));
        s.setGender("Male");
        s.setAddress("123 Street");
        s.setGuardianName("Guardian");
        s.setGuardianContact("1234567890");
        s.setLevel(level);
        s.setSection("A");
        s.setStatus(status);
        s.setUserKey(userKey);
        return studentRepository.save(s);
    }

    @Test
    void testFindByLrnAndExistsByLrn() {
        createStudent("LRN001", "STU001", "Grade 1", "user123", EnrollmentStatus.ENROLLED);

        assertThat(studentRepository.existsByLrn("LRN001")).isTrue();
        assertThat(studentRepository.findByLrn("LRN001")).isPresent();
        assertThat(studentRepository.findByLrn("LRN001").get().getStudentNumber()).isEqualTo("STU001");
    }

    @Test
    void testFindByUserKeyList() {
        createStudent("LRN002", "STU002", "Grade 2", "user456", EnrollmentStatus.ENROLLED);
        createStudent("LRN003", "STU003", "Grade 3", "user456", EnrollmentStatus.CREATED);

        List<Student> students = studentRepository.findByUserKey("user456");
        assertThat(students).hasSize(2);
    }

    @Test
    void testFindDistinctLevelsByUserKey() {
        createStudent("LRN004", "STU004", "Grade 4", "user789", EnrollmentStatus.ENROLLED);
        createStudent("LRN005", "STU005", "Grade 5", "user789", EnrollmentStatus.ENROLLED);
        createStudent("LRN006", "STU006", "Grade 5", "user789", EnrollmentStatus.CREATED);

        List<String> levels = studentRepository.findDistinctLevelsByUserKey("user789");
        assertThat(levels).containsExactlyInAnyOrder("Grade 4", "Grade 5");
    }

    @Test
    void testFindLastStudentNumber() {
        createStudent("LRN007", "STU100", "Grade 6", "user999", EnrollmentStatus.ENROLLED);
        createStudent("LRN008", "STU101", "Grade 6", "user999", EnrollmentStatus.ENROLLED);

        String lastId = studentRepository.findLastStudentNumber("STU");
        assertThat(lastId).isEqualTo("STU101");
    }

    @SuppressWarnings("null")
    @Test
    void testFindByUserKeyPage() {
        createStudent("LRN009", "STU200", "Grade 7", "userABC", EnrollmentStatus.ENROLLED);
        createStudent("LRN010", "STU201", "Grade 8", "userABC", EnrollmentStatus.ENROLLED);

        Page<Student> page = studentRepository.findByUserKey("userABC", PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent())
                .extracting(Student::getStudentNumber)
                .containsExactlyInAnyOrder("STU200", "STU201");
    }
    
}