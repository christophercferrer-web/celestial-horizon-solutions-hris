package com.sms.main.students.repository;

import com.sms.main.students.dto.StudentActivityListDTO;
import com.sms.main.students.entity.Student;
import com.sms.main.students.entity.StudentActivity;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentActivityRepository extends JpaRepository<StudentActivity, Long> {

    Page<StudentActivity> findByStudentNumberOrderByActivityDateDesc(String studentNumber, Pageable pageable);

    // Filters a student's timeline to a school-year window. COALESCE(startTime,
    // activityDate) is the activity's effective date -- the same expression the
    // list query above orders by -- so an activity scheduled with a startTime is
    // bucketed by when it happens rather than when the row was created. Bounds are
    // LocalDateTime so the caller can widen a school-year end date to the last
    // instant of 31 July instead of excluding same-day evening activities.
    @Query("SELECT a FROM StudentActivity a " +
           "WHERE a.studentNumber = :studentNumber " +
           "AND (:startDate IS NULL OR COALESCE(a.startTime, a.activityDate) >= :startDate) " +
           "AND (:endDate IS NULL OR COALESCE(a.startTime, a.activityDate) <= :endDate) " +
           "ORDER BY COALESCE(a.startTime, a.activityDate) DESC")
    Page<StudentActivity> findTimelineByDateRange(@Param("studentNumber") String studentNumber,
                                                  @Param("startDate") LocalDateTime startDate,
                                                  @Param("endDate") LocalDateTime endDate,
                                                  Pageable pageable);

    // The school year is filtered in the WHERE only. COALESCE maps an untagged row
    // to the current default year -- the same value student-activities-school-year.sql
    // backfills -- so a database where that manual script has not run yet still lists
    // its existing activities instead of returning nothing. Untagged rows therefore
    // appear under the default year only, never under every year at once.
    @Query("SELECT new com.sms.main.students.dto.StudentActivityListDTO(" +
           "a.id, a.studentNumber, a.studentName, s.level, s.section, a.activityType, a.description, a.notes, " +
           "a.location, a.handledBy, a.status, a.startTime, a.endTime, a.activityDate) " +
           "FROM StudentActivity a LEFT JOIN Student s ON s.studentNumber = a.studentNumber " +
           "WHERE (:studentName IS NULL OR LOWER(a.studentName) LIKE LOWER(CONCAT('%', :studentName, '%'))) " +
           "AND (:level IS NULL OR LOWER(s.level) = LOWER(:level)) " +
           "AND (:section IS NULL OR LOWER(s.section) = LOWER(:section)) " +
           "AND (:activityType IS NULL OR LOWER(a.activityType) = LOWER(:activityType)) " +
           "AND (:schoolYear IS NULL OR COALESCE(a.schoolYear, '2026-2027') = :schoolYear) " +
           "ORDER BY COALESCE(a.startTime, a.activityDate) DESC")
    Page<StudentActivityListDTO> findActivityListByFilters(@Param("studentName") String studentName,
                                                           @Param("level") String level,
                                                           @Param("section") String section,
                                                           @Param("activityType") String activityType,
                                                           @Param("schoolYear") String schoolYear,
                                                           Pageable pageable);

}