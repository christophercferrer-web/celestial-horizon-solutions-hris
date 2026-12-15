package com.sms.main.academics.repository;

import com.sms.main.academics.entity.Grade;
import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.Quarter;
import com.sms.main.shared.entity.Section;
import org.springframework.data.domain.PageRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class InitialGradeRepositoryTest {

    @Autowired
    private InitialGradeRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    @Test
    void getInitialGradesUsesLatestFinalGradeForQuarter() {
        Grade older = grade("SN-1", Quarter.Q1, "95.00");
        Grade latest = grade("SN-1", Quarter.Q1, "80.00");
        repository.saveAndFlush(older);
        repository.saveAndFlush(latest);

        var grades = repository.getInitialGrades(
                7L, 3L, Level.GRADE_1.name(), Section.RAINBOW.name(), PageRequest.of(0, 10));

        assertThat(grades).hasSize(1);
        assertThat(new BigDecimal(grades.getContent().get(0).getQ1Grade()))
                .isEqualByComparingTo("80.00");
    }

    private Grade grade(String studentNumber, Quarter quarter, String finalGrade) {
        Grade grade = new Grade();
        grade.setTeacherId(7L);
        grade.setSubjectId(3L);
        grade.setStudentNumber(studentNumber);
        grade.setStudentName("Doe, Jane");
        grade.setGender("FEMALE");
        grade.setSubject("Mathematics");
        grade.setLevel(Level.GRADE_1);
        grade.setSection(Section.RAINBOW);
        grade.setQuarter(quarter);
        grade.setInitialGrade(new BigDecimal("78.00"));
        grade.setFinalGrade(new BigDecimal(finalGrade));
        return grade;
    }
}