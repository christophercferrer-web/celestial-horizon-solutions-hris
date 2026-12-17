package com.hris.academics.repository;

import com.hris.academics.entity.Grade;
import com.hris.academics.entity.Level;
import com.hris.academics.entity.Quarter;
import com.hris.shared.entity.Section;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@DataJpaTest
class GradeRepositoryTest {

    @Autowired
    private GradeRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    @Test
    void findGradesByStudentNumberReturnsPersistedDescriptor() {
        Grade grade = new Grade();
        grade.setStudentNumber("SN-1");
        grade.setStudentName("Doe, Jane");
        grade.setGender("FEMALE");
        grade.setLevel(Level.GRADE_1);
        grade.setSection(Section.RAINBOW);
        grade.setQuarter(Quarter.Q1);
        grade.setSubjectId(3L);
        grade.setSubject("Mathematics");
        grade.setFinalGrade(new BigDecimal("95.00"));
        grade.setDescriptor("A");
        repository.saveAndFlush(grade);

        var result = repository.findGradesByStudentNumber("SN-1", PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
        assertEquals(95.0, result.getContent().get(0).getAverageGrade());
        assertEquals("A", result.getContent().get(0).getDescriptor());
    }

    @Test
    void findGradesByStudentNumberIncludesDescriptorOnlyRows() {
        Grade grade = new Grade();
        grade.setStudentNumber("SN-2");
        grade.setStudentName("Roe, John");
        grade.setGender("MALE");
        grade.setLevel(Level.PRESCHOOL);
        grade.setSection(Section.RAINBOW);
        grade.setQuarter(Quarter.Q1);
        grade.setSubjectId(5L);
        grade.setSubject("Language");
        grade.setDescriptor("B");
        repository.saveAndFlush(grade);

        var result = repository.findGradesByStudentNumber("SN-2", PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
        assertNull(result.getContent().get(0).getAverageGrade());
        assertEquals("B", result.getContent().get(0).getDescriptor());
    }

}