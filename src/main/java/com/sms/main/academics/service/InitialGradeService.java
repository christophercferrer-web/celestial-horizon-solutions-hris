package com.sms.main.academics.service;

import com.sms.main.academics.dto.InitialGradeProjection;
import com.sms.main.academics.entity.InitialGrade;
import com.sms.main.academics.entity.Level;
import com.sms.main.academics.repository.InitialGradeRepository;
import com.sms.main.shared.entity.Section;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class InitialGradeService {

    private final InitialGradeRepository repository;

    public InitialGradeService(InitialGradeRepository repository) {
        this.repository = repository;
    }

    public Page<InitialGrade> getInitialGrades(Long teacherId, Long subjectId, Level level, Section section, Pageable pageable) {
        Page<InitialGradeProjection> projections = repository.getInitialGrades(
            teacherId,
            subjectId,
            level != null ? level.name() : null,
            section != null ? section.name() : null,
            pageable
        );

        return projections.map(p -> {
            InitialGrade ig = new InitialGrade();
            ig.setTeacherId(p.getTeacherId());
            ig.setSubjectId(p.getSubjectId());
            ig.setStudentNumber(p.getStudentNumber());
            ig.setStudentName(p.getStudentName());
            ig.setGender(p.getGender());
            ig.setSubject(p.getSubject());
            ig.setLevel(Enum.valueOf(Level.class, p.getLevel()));
            ig.setSection(Enum.valueOf(Section.class, p.getSection()));
            // Only overwrite the default when the underlying grade actually
            // carries a school year, so older rows without one still report the
            // current school year instead of a blank value.
            if (p.getSchoolYear() != null && !p.getSchoolYear().isBlank()) {
                ig.setSchoolYear(p.getSchoolYear());
            }
            ig.setQ1Grade(p.getQ1Grade());
            ig.setQ2Grade(p.getQ2Grade());
            ig.setQ3Grade(p.getQ3Grade());
            ig.setQ4Grade(p.getQ4Grade());
            ig.setGeneralAverage(p.getGeneralAverage());
            return ig;
        });
    }

    public Page<InitialGrade> getAllInitialGrades(Pageable pageable) {
        return getInitialGrades(null, null, null, null, pageable);
    }
    
}