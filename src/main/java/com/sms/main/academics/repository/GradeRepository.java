package com.sms.main.academics.repository;

import com.sms.main.academics.entity.Grade;
import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.Quarter;
import com.sms.main.shared.entity.Section;
import com.sms.main.students.dto.StudentAverageDTO;
import com.sms.main.students.dto.StudentSubjectGradeDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GradeRepository extends JpaRepository<Grade, Long> {

    List<Grade> findByStudentNumberAndSchoolYear(String studentNumber, String schoolYear);

       Page<Grade> findByTeacherIdAndSubjectIdAndLevelAndSection(
              Long teacherId,
              Long subjectId,
              Level level,
              Section section,
              Pageable pageable
       );

       Page<Grade> findByTeacherIdAndSubjectIdAndLevelAndSectionAndQuarter(
              Long teacherId,
              Long subjectId,
              Level level,
              Section section,
              Quarter quarter,
              Pageable pageable
       );

       @Query("SELECT g FROM Grade g " +
           "WHERE (:teacherId IS NULL OR g.teacherId = :teacherId) " +
           "AND (:subjectId IS NULL OR g.subjectId = :subjectId) " +
           "AND (:level IS NULL OR g.level = :level) " +
           "AND (:section IS NULL OR g.section = :section) " +
           "AND (:quarter IS NULL OR g.quarter = :quarter)")
    List<Grade> findAllForRecompute(
           @Param("teacherId") Long teacherId,
           @Param("subjectId") Long subjectId,
           @Param("level") Level level,
           @Param("section") Section section,
           @Param("quarter") Quarter quarter);

    Page<Grade> findByQuarter(Quarter quarter, Pageable pageable);

       @Query("SELECT g FROM Grade g " +
              "WHERE (:teacherId IS NULL OR g.teacherId = :teacherId) " +
              "AND (:subjectId IS NULL OR g.subjectId = :subjectId) " +
              "AND (:level IS NULL OR g.level = :level) " +
              "AND (:section IS NULL OR g.section = :section) " +
              "AND (:quarter IS NULL OR g.quarter = :quarter) " +
              "AND (:schoolYear IS NULL OR COALESCE(g.schoolYear, '2026-2027') = :schoolYear)")
       Page<Grade> findByFilters(@Param("teacherId") Long teacherId,
                                   @Param("subjectId") Long subjectId,
                                   @Param("level") Level level,
                                   @Param("section") Section section,
                                   @Param("quarter") Quarter quarter,
                                   @Param("schoolYear") String schoolYear,
                                   Pageable pageable);

       Page<Grade> findBySchoolYear(String schoolYear, Pageable pageable);

       @Query("SELECT g FROM Grade g WHERE COALESCE(g.schoolYear, '2026-2027') = :schoolYear")
       Page<Grade> findBySchoolYearCoalesced(@Param("schoolYear") String schoolYear, Pageable pageable);

       @Query("SELECT new com.sms.main.students.dto.StudentSubjectGradeDTO(" +
              "g.studentNumber, g.studentName, g.gender, g.level, g.section, g.quarter, g.subjectId, g.subject, " +
              "AVG(g.finalGrade), MAX(g.descriptor)) " +
              "FROM Grade g " +
              "WHERE g.studentNumber = :studentNumber AND (g.finalGrade IS NOT NULL OR g.descriptor IS NOT NULL) " +
              "GROUP BY g.studentNumber, g.studentName, g.gender, g.level, g.section, g.quarter, g.subjectId, g.subject")
       Page<StudentSubjectGradeDTO> findGradesByStudentNumber(@Param("studentNumber") String studentNumber, Pageable pageable);

       // Same aggregation as above, narrowed to a single school year. school_year has
       // to join the GROUP BY as well as the WHERE: the projection averages across
       // subject rows, and leaving the year out of the grouping would let rows from
       // different years collapse into one subject's average.
       @Query("SELECT new com.sms.main.students.dto.StudentSubjectGradeDTO(" +
              "g.studentNumber, g.studentName, g.gender, g.level, g.section, g.quarter, g.subjectId, g.subject, " +
              "AVG(g.finalGrade), MAX(g.descriptor)) " +
              "FROM Grade g " +
              "WHERE g.studentNumber = :studentNumber AND (:schoolYear IS NULL OR COALESCE(g.schoolYear, '2026-2027') = :schoolYear) " +
              "AND (g.finalGrade IS NOT NULL OR g.descriptor IS NOT NULL) " +
              "GROUP BY g.studentNumber, g.studentName, g.gender, g.level, g.section, g.quarter, " +
              "g.subjectId, g.subject, g.schoolYear")
       Page<StudentSubjectGradeDTO> findGradesByStudentNumberAndSchoolYear(
              @Param("studentNumber") String studentNumber,
              @Param("schoolYear") String schoolYear,
              Pageable pageable);

       // The school year is filtered in the WHERE only, never in the GROUP BY. When a
       // year is supplied the WHERE already pins every row to that year, so a
       // student's average can never mix years; and when it is absent the grouping
       // stays exactly as before (one row per student across all years) rather than
       // splitting a student into one row per year.
       @Query("SELECT new com.sms.main.students.dto.StudentAverageDTO(" +
              "g.studentNumber, g.studentName, g.gender, g.level, g.section, AVG(g.finalGrade)) " +
              "FROM Grade g " +
              "WHERE g.level = :level AND (:quarter IS NULL OR g.quarter = :quarter) " +
              "AND (:schoolYear IS NULL OR COALESCE(g.schoolYear, '2026-2027') = :schoolYear) " +
              "AND g.finalGrade IS NOT NULL " +
              "GROUP BY g.studentNumber, g.studentName, g.gender, g.level, g.section")
       Page<StudentAverageDTO> findAverageGradesByLevel(@Param("level") Level level,
                                                        @Param("quarter") Quarter quarter,
                                                        @Param("schoolYear") String schoolYear,
                                                        Pageable pageable);

       @Query("SELECT new com.sms.main.students.dto.StudentAverageDTO(" +
              "g.studentNumber, g.studentName, g.gender, g.level, g.section, AVG(g.finalGrade)) " +
              "FROM Grade g " +
              "WHERE g.level = :level AND g.section = :section " +
              "AND (:quarter IS NULL OR g.quarter = :quarter) " +
              "AND (:schoolYear IS NULL OR COALESCE(g.schoolYear, '2026-2027') = :schoolYear) " +
              "AND g.finalGrade IS NOT NULL " +
              "GROUP BY g.studentNumber, g.studentName, g.gender, g.level, g.section")
       Page<StudentAverageDTO> findAverageGradesByLevelAndSection(@Param("level") Level level,
                                                                  @Param("section") Section section,
                                                                  @Param("quarter") Quarter quarter,
                                                                  @Param("schoolYear") String schoolYear,
                                                                  Pageable pageable);

       @Query("SELECT new com.sms.main.students.dto.StudentAverageDTO(" +
              "g.studentNumber, g.studentName, g.gender, g.level, g.section, AVG(g.finalGrade)) " +
              "FROM Grade g " +
              "WHERE g.level = :level AND g.subjectId = :subjectId " +
              "AND (:quarter IS NULL OR g.quarter = :quarter) " +
              "AND (:schoolYear IS NULL OR COALESCE(g.schoolYear, '2026-2027') = :schoolYear) " +
              "AND g.finalGrade IS NOT NULL " +
              "GROUP BY g.studentNumber, g.studentName, g.gender, g.level, g.section")
       Page<StudentAverageDTO> findAverageGradesByLevelAndSubject(@Param("level") Level level,
                                                                  @Param("subjectId") Long subjectId,
                                                                  @Param("quarter") Quarter quarter,
                                                                  @Param("schoolYear") String schoolYear,
                                                                  Pageable pageable);

       @Query("SELECT new com.sms.main.students.dto.StudentAverageDTO(" +
              "g.studentNumber, g.studentName, g.gender, g.level, g.section, AVG(g.finalGrade)) " +
              "FROM Grade g " +
              "WHERE g.level = :level AND g.section = :section AND g.subjectId = :subjectId " +
              "AND (:quarter IS NULL OR g.quarter = :quarter) " +
              "AND (:schoolYear IS NULL OR COALESCE(g.schoolYear, '2026-2027') = :schoolYear) " +
              "AND g.finalGrade IS NOT NULL " +
              "GROUP BY g.studentNumber, g.studentName, g.gender, g.level, g.section")
       Page<StudentAverageDTO> findAverageGradesByLevelAndSectionAndSubject(@Param("level") Level level,
                                                                           @Param("section") Section section,
                                                                           @Param("subjectId") Long subjectId,
                                                                           @Param("quarter") Quarter quarter,
                                                                           @Param("schoolYear") String schoolYear,
                                                                           Pageable pageable);

       @Query("SELECT new com.sms.main.students.dto.StudentSubjectGradeDTO(" +
              "g.studentNumber, g.studentName, g.gender, g.level, g.section, g.quarter, g.subjectId, g.subject, AVG(g.finalGrade)) " +
              "FROM Grade g " +
              "WHERE g.level = :level AND g.finalGrade IS NOT NULL " +
              "GROUP BY g.studentNumber, g.studentName, g.gender, g.level, g.section, g.quarter, g.subjectId, g.subject")
       Page<StudentSubjectGradeDTO> findGradesByLevel(@Param("level") Level level, Pageable pageable);

       @Query("SELECT new com.sms.main.students.dto.StudentSubjectGradeDTO(" +
              "g.studentNumber, g.studentName, g.gender, g.level, g.section, g.quarter, g.subjectId, g.subject, AVG(g.finalGrade)) " +
              "FROM Grade g " +
              "WHERE g.level = :level AND g.section = :section AND g.finalGrade IS NOT NULL " +
              "GROUP BY g.studentNumber, g.studentName, g.gender, g.level, g.section, g.quarter, g.subjectId, g.subject")
       Page<StudentSubjectGradeDTO> findGradesByLevelAndSection(@Param("level") Level level,
                                                               @Param("section") Section section,
                                                               Pageable pageable);

}