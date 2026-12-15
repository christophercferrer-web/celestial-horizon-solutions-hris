package com.sms.main.students.repository;

import com.sms.main.academics.entity.Level;
import com.sms.main.shared.entity.Section;
import com.sms.main.students.entity.StudentAttendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentAttendanceRepository extends JpaRepository<StudentAttendance, Long> {
    
    Page<StudentAttendance> findByTeacherIdAndLevelAndSection(
        Long teacherId, Level level, Section section, Pageable pageable);

    Page<StudentAttendance> findByStudentNumber(String studentNumber, Pageable pageable);

    Page<StudentAttendance> findBySchoolYear(String schoolYear, Pageable pageable);

    @Query("SELECT a FROM StudentAttendance a WHERE COALESCE(a.schoolYear, '2026-2027') = :schoolYear")
    Page<StudentAttendance> findBySchoolYearCoalesced(@Param("schoolYear") String schoolYear, Pageable pageable);

    Page<StudentAttendance> findByTeacherIdAndLevelAndSectionAndSchoolYear(
        Long teacherId, Level level, Section section, String schoolYear, Pageable pageable);

    // Scoped to a single school year. The school_year migration backfills this
    // column to NOT NULL, so an exact match is safe; a null argument would return
    // nothing, which is why the service keeps the unfiltered path separate.
    Page<StudentAttendance> findByStudentNumberAndSchoolYear(
        String studentNumber, String schoolYear, Pageable pageable);

}