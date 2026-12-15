package com.sms.main.academics.repository;

import com.sms.main.academics.entity.TeacherSchedule;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TeacherScheduleRepository extends JpaRepository<TeacherSchedule, Long> {

    List<TeacherSchedule> findByTeacherId(Long teacherId);

    // School-year scoped variants.
    //
    // teacher-schedule-school-year.sql backfills existing rows, but it is a manual,
    // versioned script rather than something the app executes, and ddl-auto=update
    // adds the column as a plain nullable one. On any database where that backfill
    // has not run, the pre-existing rows sit at NULL and an exact equality match
    // matches nothing at all -- the schedule list comes up empty.
    //
    // COALESCE maps an untagged row to the current default year, which is precisely
    // the value the backfill would have written, and it is a no-op once every row is
    // tagged. Untagged rows therefore show under the default year only, never under
    // every year at once.
    @Query(
        value = "SELECT ts FROM TeacherSchedule ts WHERE COALESCE(ts.schoolYear, '2026-2027') = :schoolYear",
        countQuery = "SELECT COUNT(ts) FROM TeacherSchedule ts WHERE COALESCE(ts.schoolYear, '2026-2027') = :schoolYear"
    )
    Page<TeacherSchedule> findBySchoolYear(@Param("schoolYear") String schoolYear, Pageable pageable);

    @Query("SELECT ts FROM TeacherSchedule ts "
         + "WHERE ts.teacherId = :teacherId AND COALESCE(ts.schoolYear, '2026-2027') = :schoolYear")
    List<TeacherSchedule> findByTeacherIdAndSchoolYear(
        @Param("teacherId") Long teacherId,
        @Param("schoolYear") String schoolYear
    );

    @Query(
        value = "SELECT * FROM teacher_schedule ts WHERE ts.level = :level AND ts.section = :section",
        nativeQuery = true
    )
    List<TeacherSchedule> findScheduleByLevelAndSection(
        @Param("level") String level,
        @Param("section") String section
    );
    
}