package com.sms.main.academics.repository;

import com.sms.main.academics.entity.CharacterTraits;
import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.Quarter;
import com.sms.main.shared.entity.Section;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CharacterTraitsRepository extends JpaRepository<CharacterTraits, Long> {

    List<CharacterTraits> findByStudentNumber(String studentNumber);

    Page<CharacterTraits> findByStudentNumberOrderByIdDesc(String studentNumber, Pageable pageable);

    // Scoped to a single school year; school_year is NOT NULL after the migration.
    Page<CharacterTraits> findByStudentNumberAndSchoolYearOrderByIdDesc(
            String studentNumber, String schoolYear, Pageable pageable);

    List<CharacterTraits> findByTeacherId(Long teacherId);

    List<CharacterTraits> findByQuarter(Quarter quarter);

    Page<CharacterTraits> findByQuarter(Quarter quarter, Pageable pageable);

    Page<CharacterTraits> findByTeacherIdAndLevelAndSection(
        Long teacherId, Level level, Section section, Pageable pageable);

    Page<CharacterTraits> findByTeacherIdAndLevelAndSectionAndQuarter(
        Long teacherId, Level level, Section section, Quarter quarter, Pageable pageable);

}