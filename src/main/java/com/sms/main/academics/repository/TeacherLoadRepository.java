package com.sms.main.academics.repository;

import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.TeacherLoad;
import com.sms.main.shared.entity.Section;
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
