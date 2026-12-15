package com.sms.main.academics.repository;

import com.sms.main.academics.dto.InitialGradeProjection;
import com.sms.main.academics.entity.Grade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface InitialGradeRepository extends JpaRepository<Grade, Long> {

    @Query(value = """
    SELECT 
        g.teacher_id AS teacherId,
        g.subject_id AS subjectId,
        g.student_number AS studentNumber,
        g.student_name AS studentName,
        g.gender AS gender,
        g.subject AS subject,
        g.level AS level,
        g.section AS section,
        g.school_year AS schoolYear,
        MAX(CASE WHEN g.quarter = 'Q1' THEN g.final_grade END) AS q1Grade,
        MAX(CASE WHEN g.quarter = 'Q2' THEN g.final_grade END) AS q2Grade,
        MAX(CASE WHEN g.quarter = 'Q3' THEN g.final_grade END) AS q3Grade,
        MAX(CASE WHEN g.quarter = 'Q4' THEN g.final_grade END) AS q4Grade,
        ROUND(
            (
                COALESCE(MAX(CASE WHEN g.quarter = 'Q1' THEN g.final_grade END), 0) +
                COALESCE(MAX(CASE WHEN g.quarter = 'Q2' THEN g.final_grade END), 0) +
                COALESCE(MAX(CASE WHEN g.quarter = 'Q3' THEN g.final_grade END), 0) +
                COALESCE(MAX(CASE WHEN g.quarter = 'Q4' THEN g.final_grade END), 0)
            ) /
            NULLIF(
                (CASE WHEN MAX(CASE WHEN g.quarter = 'Q1' THEN g.final_grade END) IS NOT NULL THEN 1 ELSE 0 END +
                 CASE WHEN MAX(CASE WHEN g.quarter = 'Q2' THEN g.final_grade END) IS NOT NULL THEN 1 ELSE 0 END +
                 CASE WHEN MAX(CASE WHEN g.quarter = 'Q3' THEN g.final_grade END) IS NOT NULL THEN 1 ELSE 0 END +
                 CASE WHEN MAX(CASE WHEN g.quarter = 'Q4' THEN g.final_grade END) IS NOT NULL THEN 1 ELSE 0 END),
                0
            ), 2
        ) AS generalAverage
    FROM grades g
    WHERE (:teacherId IS NULL OR g.teacher_id = :teacherId)
      AND (:subjectId IS NULL OR g.subject_id = :subjectId)
      AND (:level IS NULL OR g.level = :level)
      AND (:section IS NULL OR g.section = :section)
            AND g.id = (
                    SELECT MAX(latest.id)
                    FROM grades latest
                    WHERE latest.student_number = g.student_number
                        AND COALESCE(latest.teacher_id, -1) = COALESCE(g.teacher_id, -1)
                        AND COALESCE(latest.subject_id, -1) = COALESCE(g.subject_id, -1)
                        AND COALESCE(latest.level, '') = COALESCE(g.level, '')
                        AND COALESCE(latest.section, '') = COALESCE(g.section, '')
                        AND COALESCE(latest.school_year, '') = COALESCE(g.school_year, '')
                        AND latest.quarter = g.quarter
            )
    GROUP BY g.teacher_id, g.subject_id, g.student_number, g.student_name, g.gender, g.subject, g.level, g.section, g.school_year
    """,
    countQuery = """
    SELECT COUNT(DISTINCT g.student_number)
    FROM grades g
    WHERE (:teacherId IS NULL OR g.teacher_id = :teacherId)
      AND (:subjectId IS NULL OR g.subject_id = :subjectId)
      AND (:level IS NULL OR g.level = :level)
      AND (:section IS NULL OR g.section = :section)
    """,
    nativeQuery = true)

    Page<InitialGradeProjection> getInitialGrades(Long teacherId, Long subjectId, String level, String section, Pageable pageable);

}