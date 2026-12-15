package com.sms.main.academics.service;

import com.sms.main.academics.entity.CharacterTraits;
import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.Quarter;
import com.sms.main.academics.repository.CharacterTraitsRepository;
import com.sms.main.shared.entity.Section;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@SuppressWarnings("null")
public class CharacterTraitsService {

    private final CharacterTraitsRepository repository;

    public CharacterTraitsService(CharacterTraitsRepository repository) {
        this.repository = repository;
    }

    public CharacterTraits saveTraits(CharacterTraits traits) {
        return repository.save(traits);
    }

    public Page<CharacterTraits> getAllTraits(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<CharacterTraits> getTraitsByTeacherAndFilters(
            Long teacherId, Level level, Section section, Pageable pageable) {
        return repository.findByTeacherIdAndLevelAndSection(
                teacherId, level, section, pageable);
    }

    public Page<CharacterTraits> getTraitsByTeacherAndFiltersAndQuarter(
            Long teacherId, Level level, Section section, Quarter quarter, Pageable pageable) {
        return repository.findByTeacherIdAndLevelAndSectionAndQuarter(
                teacherId, level, section, quarter, pageable);
    }

    public Page<CharacterTraits> getTraitsByQuarter(Quarter quarter, Pageable pageable) {
        return repository.findByQuarter(quarter, pageable);
    }

    public Page<CharacterTraits> getTraitsByStudentNumber(String studentNumber, Pageable pageable) {
        return repository.findByStudentNumberOrderByIdDesc(studentNumber, pageable);
    }

    /**
     * Traits for one student within a single school year. A blank or missing year
     * falls back to the unfiltered lookup.
     */
    public Page<CharacterTraits> getTraitsByStudentNumberAndSchoolYear(
            String studentNumber, String schoolYear, Pageable pageable) {
        if (schoolYear == null || schoolYear.isBlank()) {
            return getTraitsByStudentNumber(studentNumber, pageable);
        }
        return repository.findByStudentNumberAndSchoolYearOrderByIdDesc(studentNumber, schoolYear.trim(), pageable);
    }

    public CharacterTraits getTraitsById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Traits not found"));
    }

    public void deleteTraits(Long id) {
        repository.deleteById(id);
    }
    
}