package com.sms.main.academics.service;

import com.sms.main.academics.entity.CharacterTraits;
import com.sms.main.academics.entity.Grade;
import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.QuarterlyRemarks;
import com.sms.main.academics.entity.Teacher;
import com.sms.main.academics.entity.TeacherLoad;
import com.sms.main.academics.repository.CharacterTraitsRepository;
import com.sms.main.academics.repository.GradeRepository;
import com.sms.main.academics.repository.QuarterlyRemarksRepository;
import com.sms.main.academics.repository.TeacherLoadRepository;
import com.sms.main.academics.repository.TeacherRepository;
import com.sms.main.shared.entity.Section;
import com.sms.main.students.entity.Student;
import com.sms.main.students.repository.StudentRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service for transferring a student to another section.
 *
 * <ul>
 *   <li>Updates {@code students.section}.</li>
 *   <li>Updates the {@code section} field on {@code grades}, {@code traits} and
 *       {@code remarks} for that student (current school year).</li>
 *   <li>Re-points {@code teacher_id} on {@code grades} and {@code remarks} to the
 *       teacher who handles that subject in the target section (subject-specific),
 *       resolved via {@code teacher_load}, falling back to an existing grade in the
 *       target section for the same subject.</li>
 *   <li>{@code traits} has no subject column, so only its section is moved; its
 *       teacher_id is left as recorded.</li>
 * </ul>
 */
@Service
public class StudentTransferService {

    private final StudentRepository studentRepository;
    private final GradeRepository gradeRepository;
    private final CharacterTraitsRepository characterTraitsRepository;
    private final QuarterlyRemarksRepository quarterlyRemarksRepository;
    private final TeacherLoadRepository teacherLoadRepository;
    private final TeacherRepository teacherRepository;

    public StudentTransferService(StudentRepository studentRepository,
                                  GradeRepository gradeRepository,
                                  CharacterTraitsRepository characterTraitsRepository,
                                  QuarterlyRemarksRepository quarterlyRemarksRepository,
                                  TeacherLoadRepository teacherLoadRepository,
                                  TeacherRepository teacherRepository) {
        this.studentRepository = studentRepository;
        this.gradeRepository = gradeRepository;
        this.characterTraitsRepository = characterTraitsRepository;
        this.quarterlyRemarksRepository = quarterlyRemarksRepository;
        this.teacherLoadRepository = teacherLoadRepository;
        this.teacherRepository = teacherRepository;
    }

    public record PreviewResult(
            String studentNumber,
            String studentName,
            String fromSection,
            String toSection,
            int gradeCount,
            int traitCount,
            int remarkCount,
            List<SubjectTeacher> subjectTeachers,
            List<String> warnings
    ) {
        public record SubjectTeacher(Long subjectId, String subject, Long teacherId, String teacherLabel) {}
    }

    public record TransferResult(
            String studentNumber,
            String studentName,
            String fromSection,
            String toSection,
            int gradesUpdated,
            int traitsUpdated,
            int remarksUpdated,
            List<SubjectTeacher> subjectTeachers,
            List<String> warnings
    ) {
        public record SubjectTeacher(Long subjectId, String subject, Long teacherId, String teacherLabel) {}
    }
    @Transactional
    public TransferResult transferStudent(String studentNumber, String targetSectionName) {
        Section targetSection = parseSection(targetSectionName);

        Student student = studentRepository.findByStudentNumber(studentNumber)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentNumber));

        String currentSection = student.getSection();
        if (currentSection != null && currentSection.equalsIgnoreCase(targetSection.name())) {
            throw new IllegalArgumentException("Student is already in section " + targetSection.name());
        }

        String schoolYear = student.getSchoolYear();
        if (schoolYear == null || schoolYear.isBlank()) {
            schoolYear = "2026-2027";
        }

        Level level = parseLevel(student.getLevel());

        // 1. Update the student's section.
        student.setSection(targetSection.name());
        studentRepository.save(student);

        // 2. Grades: move section + re-point subject-specific teacher_id.
        List<Grade> grades = gradeRepository.findByStudentNumberAndSchoolYear(studentNumber, schoolYear);
        for (Grade g : grades) {
            g.setSection(targetSection);
            Long teacherId = resolveTeacherId(g.getSubjectId(), targetSection, level, schoolYear);
            if (teacherId != null) {
                g.setTeacherId(teacherId);
            }
            gradeRepository.save(g);
        }

        // 3. Traits: move section only (no subject column → no subject-based teacher).
        List<CharacterTraits> traits = characterTraitsRepository
                .findByStudentNumberAndSchoolYearOrderByIdDesc(studentNumber, schoolYear, Pageable.unpaged())
                .getContent();
        for (CharacterTraits t : traits) {
            t.setSection(targetSection);
            characterTraitsRepository.save(t);
        }

        // 4. Remarks: move section + re-point subject-specific teacher_id.
        List<QuarterlyRemarks> remarks = quarterlyRemarksRepository
                .findByStudentNumberAndSchoolYearOrderByIdDesc(studentNumber, schoolYear, Pageable.unpaged())
                .getContent();
        for (QuarterlyRemarks r : remarks) {
            r.setSection(targetSection);
            Long teacherId = resolveTeacherId(r.getSubjectId(), targetSection, level, schoolYear);
            if (teacherId != null) {
                r.setTeacherId(teacherId);
            }
            quarterlyRemarksRepository.save(r);
        }

        return buildTransferResult(student, currentSection, targetSection, grades, traits, remarks);
    }

    public PreviewResult previewTransfer(String studentNumber, String targetSectionName) {
        Section targetSection = parseSection(targetSectionName);

        Student student = studentRepository.findByStudentNumber(studentNumber)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentNumber));

        String currentSection = student.getSection();
        String schoolYear = student.getSchoolYear();
        if (schoolYear == null || schoolYear.isBlank()) {
            schoolYear = "2026-2027";
        }
        Level level = parseLevel(student.getLevel());

        List<Grade> grades = gradeRepository.findByStudentNumberAndSchoolYear(studentNumber, schoolYear);
        List<CharacterTraits> traits = characterTraitsRepository
                .findByStudentNumberAndSchoolYearOrderByIdDesc(studentNumber, schoolYear, Pageable.unpaged())
                .getContent();
        List<QuarterlyRemarks> remarks = quarterlyRemarksRepository
                .findByStudentNumberAndSchoolYearOrderByIdDesc(studentNumber, schoolYear, Pageable.unpaged())
                .getContent();

        Map<Long, PreviewResult.SubjectTeacher> map = new LinkedHashMap<>();
        for (Grade g : grades) {
            if (g.getSubjectId() == null) continue;
            Long teacherId = resolveTeacherId(g.getSubjectId(), targetSection, level, schoolYear);
            map.put(g.getSubjectId(), new PreviewResult.SubjectTeacher(
                    g.getSubjectId(), g.getSubject(), teacherId, teacherLabel(teacherId)));
        }
        for (QuarterlyRemarks r : remarks) {
            if (r.getSubjectId() == null) continue;
            Long teacherId = resolveTeacherId(r.getSubjectId(), targetSection, level, schoolYear);
            map.merge(r.getSubjectId(), new PreviewResult.SubjectTeacher(
                    r.getSubjectId(), r.getSubject(), teacherId, teacherLabel(teacherId)),
                    (existing, replacement) -> replacement.teacherId() != null ? replacement : existing);
        }

        List<String> warnings = map.values().stream()
                .filter(st -> st.teacherId() == null)
                .map(PreviewResult.SubjectTeacher::subject)
                .toList();

        return new PreviewResult(
                student.getStudentNumber(),
                student.getFirstName() + " " + student.getLastName(),
                currentSection,
                targetSection.name(),
                grades.size(),
                traits.size(),
                remarks.size(),
                new ArrayList<>(map.values()),
                warnings
        );
    }

    private TransferResult buildTransferResult(Student student, String currentSection, Section targetSection,
                                               List<Grade> grades, List<CharacterTraits> traits,
                                               List<QuarterlyRemarks> remarks) {
        Map<Long, TransferResult.SubjectTeacher> map = new LinkedHashMap<>();
        for (Grade g : grades) {
            if (g.getSubjectId() == null) continue;
            map.put(g.getSubjectId(), new TransferResult.SubjectTeacher(
                    g.getSubjectId(), g.getSubject(), g.getTeacherId(), teacherLabel(g.getTeacherId())));
        }
        for (QuarterlyRemarks r : remarks) {
            if (r.getSubjectId() == null) continue;
            map.merge(r.getSubjectId(), new TransferResult.SubjectTeacher(
                    r.getSubjectId(), r.getSubject(), r.getTeacherId(), teacherLabel(r.getTeacherId())),
                    (existing, replacement) -> replacement.teacherId() != null ? replacement : existing);
        }

        return new TransferResult(
                student.getStudentNumber(),
                student.getFirstName() + " " + student.getLastName(),
                currentSection,
                targetSection.name(),
                grades.size(),
                traits.size(),
                remarks.size(),
                new ArrayList<>(map.values()),
                Collections.emptyList()
        );
    }

    private Section parseSection(String name) {
        try {
            return Section.valueOf(name == null ? "" : name.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid section: " + name);
        }
    }

    private Level parseLevel(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Level.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    /**
     * Resolves the teacher who handles a subject in the target section.
     * Primary source: teacher_load (subject + section + level).
     * Fallback: an existing grade in the target section for the same subject,
     * reflecting the subject-specific teacher_id already used there.
     */
    private Long resolveTeacherId(Long subjectId, Section targetSection, Level level, String schoolYear) {
        if (subjectId == null || level == null) {
            return null;
        }

        Optional<TeacherLoad> load = teacherLoadRepository
                .findBySubjectIdAndSectionAndLevel(String.valueOf(subjectId), targetSection, level);
        if (load.isPresent() && load.get().getTeacherId() != null) {
            return load.get().getTeacherId();
        }

        List<Grade> refGrades = gradeRepository.findAllForRecompute(null, subjectId, level, targetSection, null);
        for (Grade g : refGrades) {
            if (g.getTeacherId() != null
                    && (schoolYear == null || schoolYear.equals(g.getSchoolYear()))) {
                return g.getTeacherId();
            }
        }
        return null;
    }

    private String teacherLabel(Long teacherId) {
        if (teacherId == null) {
            return null;
        }
        return teacherRepository.findById(teacherId)
                .map(t -> t.getEmployeeNumber() != null && !t.getEmployeeNumber().isBlank()
                        ? t.getEmployeeNumber()
                        : "Teacher #" + teacherId)
                .orElse("Teacher #" + teacherId);
    }
}

