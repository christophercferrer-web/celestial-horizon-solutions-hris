package com.sms.main.academics.service;

import com.sms.main.academics.entity.Grade;
import com.sms.main.academics.entity.Level;
import com.sms.main.academics.repository.GradeRepository;
import com.sms.main.shared.entity.Section;
import com.sms.main.students.entity.Student;
import com.sms.main.students.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GradeServiceTest {

    @Mock
    private GradeRepository gradeRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private InlineGradeService inlineGradeService;

    @InjectMocks
    private GradeService service;

    @Test
    void saveGrade_delegatesToRepository() {
        Grade g = new Grade();
        g.setId(1L);
        when(gradeRepository.save(g)).thenReturn(g);

        Grade res = service.saveGrade(g);

        assertEquals(g, res);
        verify(gradeRepository).save(g);
    }

    @Test
    void createGradeWithStudentInfo_populatesStudentFields() {
        Grade g = new Grade();
        g.setStudentNumber("SN001");

        Student s = new Student();
        s.setFirstName("John");
        s.setLastName("Doe");
        s.setGender("MALE");

        when(studentRepository.findByStudentNumber("SN001")).thenReturn(Optional.of(s));
        when(gradeRepository.save(any(Grade.class))).thenAnswer(inv -> inv.getArgument(0));

        Grade saved = service.createGradeWithStudentInfo(g);

        assertEquals("Doe, John", saved.getStudentName());
        assertEquals("MALE", saved.getGender());
        verify(studentRepository).findByStudentNumber("SN001");
        verify(gradeRepository).save(any(Grade.class));
    }

    @Test
    void teacherGradeQueryAllowsLevelAndSectionWithoutSubject() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Grade> expected = Page.empty(pageable);
        when(gradeRepository.findByFilters(7L, null, Level.GRADE_2, Section.SKY, null, null, pageable))
                .thenReturn(expected);

        Page<Grade> result = service.getGradesByTeacherAndSubject(
                7L, null, Level.GRADE_2, Section.SKY, null, pageable);

        assertSame(expected, result);
        verify(gradeRepository).findByFilters(7L, null, Level.GRADE_2, Section.SKY, null, null, pageable);
    }

    @Test
    void teacherGradeQueryRequiresTeacherId() {
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                service.getGradesByTeacherAndSubject(
                        null, null, Level.GRADE_2, Section.SKY, null, PageRequest.of(0, 20)));

        assertEquals("Missing teacher ID for teacher grade query", exception.getMessage());
    }

    @Test
    void partialUpdateGradePersistsExplicitDisplayedFinalGrade() {
        Grade grade = new Grade();
        grade.setId(1L);
        grade.setWwws(new BigDecimal("45.00"));
        grade.setPtws(new BigDecimal("27.00"));
        grade.setQaws(new BigDecimal("27.00"));
        when(gradeRepository.findById(1L)).thenReturn(Optional.of(grade));
        when(gradeRepository.save(grade)).thenReturn(grade);

        Grade saved = service.partialUpdateGrade(1L, Map.of(
                "initialGrade", 90.40,
                "finalGrade", 92));

        assertEquals(new BigDecimal("90.4"), saved.getInitialGrade());
        assertEquals(new BigDecimal("92"), saved.getFinalGrade());
        verify(gradeRepository).save(grade);
    }

    @Test
    void partialUpdateGradeRecomputesFinalGradeAndIgnoresStaleDerivedGradesForComponentEdits() {
        Grade grade = new Grade();
        grade.setId(20L);
        when(gradeRepository.findById(20L)).thenReturn(Optional.of(grade));
        when(gradeRepository.save(grade)).thenReturn(grade);

        Grade saved = service.partialUpdateGrade(20L, Map.of(
                "ww1", 90,
                "wwps", 100,
                "pt1", 90,
                "ptps", 100,
                "qa", 90,
                "qaps", 100,
                "initialGrade", 90.00,
                "finalGrade", 100));

        assertEquals(new BigDecimal("90.00"), saved.getInitialGrade());
        assertEquals(new BigDecimal("91.00"), saved.getFinalGrade());
        verify(gradeRepository).save(grade);
    }

    @Test
    void partialUpdateGradeRecomputesWeightedScoresAndIgnoresStaleDerivedGrades() {
        Grade grade = new Grade();
        grade.setId(21L);
        grade.setPt1(90.0);
        grade.setPtps(100.0);
        grade.setQa(90.0);
        grade.setQaps(100.0);
        when(gradeRepository.findById(21L)).thenReturn(Optional.of(grade));
        when(gradeRepository.save(grade)).thenReturn(grade);

        Grade saved = service.partialUpdateGrade(21L, Map.of(
                "wwws", 18.00,
                "ptws", 45.00,
                "qaws", 27.00,
                "initialGrade", 90.00,
                "finalGrade", 100));

        assertEquals(0, new BigDecimal("18.00").compareTo(saved.getWwws()));
        assertEquals(0, new BigDecimal("45.00").compareTo(saved.getPtws()));
        assertEquals(0, new BigDecimal("27.00").compareTo(saved.getQaws()));
        assertEquals(0, new BigDecimal("90.00").compareTo(saved.getInitialGrade()));
        assertEquals(0, new BigDecimal("91.00").compareTo(saved.getFinalGrade()));
        verify(gradeRepository).save(grade);
    }

    @Test
    void partialUpdateGradeUsesTwentySixtyTwentyForGradeOneComputer() {
        Grade grade = new Grade();
        grade.setId(1L);
        grade.setSubjectId(6L);
        grade.setLevel(Level.GRADE_1);
        when(gradeRepository.findById(1L)).thenReturn(Optional.of(grade));
        when(gradeRepository.save(grade)).thenReturn(grade);

        Grade saved = service.partialUpdateGrade(1L, Map.of(
                "pt1", 45,
                "ptps", 50,
                "qa", 40,
                "qaps", 50));

        assertEquals(new BigDecimal("54.00"), saved.getPtws());
        assertEquals(new BigDecimal("16.00"), saved.getQaws());
    }

    @Test
    void partialUpdateGradeKeepsDefaultWeightsForOtherSubjects() {
        Grade grade = new Grade();
        grade.setId(1L);
        grade.setSubjectId(9L);
        grade.setLevel(Level.GRADE_4);
        when(gradeRepository.findById(1L)).thenReturn(Optional.of(grade));
        when(gradeRepository.save(grade)).thenReturn(grade);

        Grade saved = service.partialUpdateGrade(1L, Map.of(
                "pt1", 45,
                "ptps", 50,
                "qa", 40,
                "qaps", 50));

        assertEquals(new BigDecimal("45.00"), saved.getPtws());
        assertEquals(new BigDecimal("24.00"), saved.getQaws());
    }

    @Test
    void partialUpdateGradeSetsGradeOneDescriptorFromFinalGrade() {
        assertEquals("E", updateGradeOneFinalGrade(1L, 64).getDescriptor());
        assertEquals("D", updateGradeOneFinalGrade(2L, 65).getDescriptor());
        assertEquals("D", updateGradeOneFinalGrade(3L, 74).getDescriptor());
        assertEquals("C", updateGradeOneFinalGrade(4L, 75).getDescriptor());
        assertEquals("C", updateGradeOneFinalGrade(5L, 79).getDescriptor());
        assertEquals("B", updateGradeOneFinalGrade(6L, 80).getDescriptor());
        assertEquals("B", updateGradeOneFinalGrade(7L, 89).getDescriptor());
        assertEquals("A", updateGradeOneFinalGrade(8L, 90).getDescriptor());
        assertEquals("A", updateGradeOneFinalGrade(9L, 100).getDescriptor());
    }

    @Test
    void partialUpdateGradeDoesNotReplaceDescriptorForOtherLevels() {
        Grade grade = new Grade();
        grade.setId(10L);
        grade.setLevel(Level.GRADE_2);
        grade.setDescriptor("Existing");
        when(gradeRepository.findById(10L)).thenReturn(Optional.of(grade));
        when(gradeRepository.save(grade)).thenReturn(grade);

        Grade saved = service.partialUpdateGrade(10L, Map.of("finalGrade", 95));

        assertEquals("Existing", saved.getDescriptor());
    }

    @Test
    void partialUpdateGradeKeepsWeightedScoresWhenPossiblePointsAreNotStored() {
        Grade grade = new Grade();
        grade.setId(30L);
        grade.setWwws(new BigDecimal("45.00"));
        grade.setPtws(new BigDecimal("27.00"));
        grade.setQaws(new BigDecimal("27.00"));
        when(gradeRepository.findById(30L)).thenReturn(Optional.of(grade));
        when(gradeRepository.save(grade)).thenReturn(grade);

        // The grading page syncs PPS/QPS from the inline row and never stores
        // them per row, so a recompute (the Reload Grades button) must keep the
        // weighted scores it cannot recalculate instead of clearing them.
        Grade saved = service.partialUpdateGrade(30L, Map.of(
                "initialGrade", 90.40,
                "finalGrade", 92));

        assertEquals(0, new BigDecimal("27.00").compareTo(saved.getPtws()));
        assertEquals(0, new BigDecimal("27.00").compareTo(saved.getQaws()));
        assertEquals(new BigDecimal("90.4"), saved.getInitialGrade());
        assertEquals(new BigDecimal("92"), saved.getFinalGrade());
        verify(gradeRepository).save(grade);
    }

    @Test
    void partialUpdateGradePersistsClientWrittenWeightedScoreWithoutPossiblePoints() {
        Grade grade = new Grade();
        grade.setId(31L);
        when(gradeRepository.findById(31L)).thenReturn(Optional.of(grade));
        when(gradeRepository.save(grade)).thenReturn(grade);

        // The page writes back the WS it displayed (computed from the class
        // inline PPS) together with the new total; the server must store that
        // WS even though the row carries no per-row possible-point value.
        Grade saved = service.partialUpdateGrade(31L, Map.of(
                "pttotal", 45,
                "ptws", 37.5,
                "wwtotal", 40,
                "wwws", 26.67,
                "qaws", 24.0));

        assertEquals(0, new BigDecimal("37.5").compareTo(saved.getPtws()));
        assertEquals(0, new BigDecimal("26.67").compareTo(saved.getWwws()));
        assertEquals(0, new BigDecimal("24.0").compareTo(saved.getQaws()));
        verify(gradeRepository).save(grade);
    }

    private Grade updateGradeOneFinalGrade(Long id, int finalGrade) {
        Grade grade = new Grade();
        grade.setId(id);
        grade.setLevel(Level.GRADE_1);
        when(gradeRepository.findById(id)).thenReturn(Optional.of(grade));
        when(gradeRepository.save(grade)).thenReturn(grade);
        return service.partialUpdateGrade(id, Map.of("finalGrade", finalGrade));
    }
}
