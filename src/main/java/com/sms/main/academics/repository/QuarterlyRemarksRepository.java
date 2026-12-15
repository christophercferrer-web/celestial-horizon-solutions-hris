package com.sms.main.academics.repository;

import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.QuarterlyRemarks;
import com.sms.main.shared.entity.Section;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuarterlyRemarksRepository extends JpaRepository<QuarterlyRemarks, Long> {

    Page<QuarterlyRemarks> findByTeacherIdAndSubjectIdAndLevelAndSection(
            Long teacherId,
            Long subjectId,
            Level level,
            Section section,
            Pageable pageable
    );

    Page<QuarterlyRemarks> findByTeacherIdAndLevelAndSection(
            Long teacherId,
            Level level,
            Section section,
            Pageable pageable
    );

    Page<QuarterlyRemarks> findByStudentNumberOrderByIdDesc(String studentNumber, Pageable pageable);

    // Scoped to a single school year; school_year is NOT NULL after the migration.
    Page<QuarterlyRemarks> findByStudentNumberAndSchoolYearOrderByIdDesc(
            String studentNumber, String schoolYear, Pageable pageable);

}