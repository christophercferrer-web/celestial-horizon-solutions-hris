package com.hris.academics.repository;

import com.hris.academics.entity.Level;
import com.hris.academics.entity.TeacherLoad;
import com.hris.shared.entity.Section;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Resolves which teacher handles a subject within a given section/level.
 * Used by the student transfer feature to carry over the subject-specific
 * teacher_id when a student moves to another section.
 */
public interface TeacherLoadRepository extends JpaRepository<TeacherLoad, Long> {

    Optional<TeacherLoad> findBySubjectIdAndSectionAndLevel(String subjectId, Section section, Level level);

}