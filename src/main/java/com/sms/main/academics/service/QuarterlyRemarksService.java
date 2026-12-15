package com.sms.main.academics.service;

import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.QuarterlyRemarks;
import com.sms.main.academics.repository.QuarterlyRemarksRepository;
import com.sms.main.shared.entity.Section;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@SuppressWarnings("null")
public class QuarterlyRemarksService {

    private final QuarterlyRemarksRepository repository;

       QuarterlyRemarksService(QuarterlyRemarksRepository repository) {
              this.repository = repository;
       }

    public Page<QuarterlyRemarks> getAllRemarks(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<QuarterlyRemarks> getRemarksByTeacherAndSubject(
            Long teacherId,
            Long subjectId,
            Level level,
            Section section,
            Pageable pageable) {

        if (teacherId == null || subjectId == null || level == null || section == null) {
            throw new RuntimeException("Missing required parameters for teacher remarks query");
        }

        return repository.findByTeacherIdAndSubjectIdAndLevelAndSection(
                teacherId,
                subjectId,
                level,
                section,
                pageable
        );
    }

    public Page<QuarterlyRemarks> getRemarksByTeacherAndSection(
            Long teacherId,
            Level level,
            Section section,
            Pageable pageable) {

        if (teacherId == null || level == null || section == null) {
            throw new RuntimeException("Missing required parameters for teacher remarks query");
        }

        return repository.findByTeacherIdAndLevelAndSection(
                teacherId,
                level,
                section,
                pageable
        );
    }

    public Optional<QuarterlyRemarks> getRemarksById(Long id) {
        return repository.findById(id);
    }

    public Page<QuarterlyRemarks> getRemarksByStudentNumber(String studentNumber, Pageable pageable) {
        return repository.findByStudentNumberOrderByIdDesc(studentNumber, pageable);
    }

    /**
     * Remarks for one student within a single school year. A blank or missing year
     * falls back to the unfiltered lookup.
     */
    public Page<QuarterlyRemarks> getRemarksByStudentNumberAndSchoolYear(
            String studentNumber, String schoolYear, Pageable pageable) {
        if (schoolYear == null || schoolYear.isBlank()) {
            return getRemarksByStudentNumber(studentNumber, pageable);
        }
        return repository.findByStudentNumberAndSchoolYearOrderByIdDesc(studentNumber, schoolYear.trim(), pageable);
    }

    public QuarterlyRemarks saveRemarks(QuarterlyRemarks remarks) {
        return repository.save(remarks);
    }

    public QuarterlyRemarks updateRemarks(Long id, QuarterlyRemarks updated) {
        return repository.findById(id)
                .map(existing -> {
                    if (updated.getTeacherId() != null) {
                        existing.setTeacherId(updated.getTeacherId());
                    }
                    if (updated.getStudentNumber() != null) {
                        existing.setStudentNumber(updated.getStudentNumber());
                    }
                    if (updated.getStudentName() != null) {
                        existing.setStudentName(updated.getStudentName());
                    }
                    if (updated.getGender() != null) {
                        existing.setGender(updated.getGender());
                    }
                    if (updated.getSubjectId() != null) {
                        existing.setSubjectId(updated.getSubjectId());
                    }
                    if (updated.getSubject() != null) {
                        existing.setSubject(updated.getSubject());
                    }
                    if (updated.getLevel() != null) {
                        existing.setLevel(updated.getLevel());
                    }
                    if (updated.getSection() != null) {
                        existing.setSection(updated.getSection());
                    }
                    if (updated.getQuarter() != null) {
                        existing.setQuarter(updated.getQuarter());
                    }
                    if (updated.getRemarks() != null) {
                        existing.setRemarks(updated.getRemarks());
                    }
                    return repository.save(existing);
                })
                .orElseThrow(() -> new RuntimeException("Remarks not found with id " + id));
    }

    public void deleteRemarks(Long id) {
        repository.deleteById(id);
    }

}