package com.sms.main.academics.service;

import com.sms.main.academics.entity.Level;
import com.sms.main.students.entity.EnrollmentStatus;
import com.sms.main.students.entity.Student;
import com.sms.main.students.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service for promoting all students to the next grade level.
 * <ul>
 *   <li>PRESCHOOL → KINDERGARTEN → GRADE_1 → ... → GRADE_6</li>
 *   <li>Students at GRADE_6 are marked {@code FOR_GRADUATION} (status updated).</li>
 *   <li>Students with no level set are skipped.</li>
 * </ul>
 */
@Service
public class StudentPromotionService {

    private static final Map<Level, Level> PROMOTION_MAP = Map.of(
            Level.PRESCHOOL, Level.KINDERGARTEN,
            Level.KINDERGARTEN, Level.GRADE_1,
            Level.GRADE_1, Level.GRADE_2,
            Level.GRADE_2, Level.GRADE_3,
            Level.GRADE_3, Level.GRADE_4,
            Level.GRADE_4, Level.GRADE_5,
            Level.GRADE_5, Level.GRADE_6
    );

    private final StudentRepository studentRepository;

    public StudentPromotionService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional
    public PromotionResult promoteAll() {
        List<Student> students = studentRepository.findAll();
        List<PromotedStudent> promoted = new ArrayList<>();
        List<PromotedStudent> graduated = new ArrayList<>();
        List<String> skipped = new ArrayList<>();

        for (Student student : students) {
            Level current = parseLevel(student.getLevel());
            if (current == null) {
                skipped.add(student.getStudentNumber() + " - level not set");
                continue;
            }
            Level next = PROMOTION_MAP.get(current);
            if (next == null) {
                // Already at highest level (GRADE_6) — mark for graduation instead of skipping
                student.setStatus(EnrollmentStatus.FOR_GRADUATION);
                studentRepository.save(student);
                graduated.add(new PromotedStudent(
                        student.getStudentNumber(),
                        student.getFirstName() + " " + student.getLastName(),
                        current.name(),
                        "FOR GRADUATION"
                ));
                continue;
            }
            student.setLevel(next.name());
            student.setStatus(EnrollmentStatus.CREATED);
            studentRepository.save(student);
            promoted.add(new PromotedStudent(
                    student.getStudentNumber(),
                    student.getFirstName() + " " + student.getLastName(),
                    current.name(),
                    next.name()
            ));
        }

        return new PromotionResult(promoted, graduated, skipped);
    }

    private Level parseLevel(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Level.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            try {
                return Level.valueOf(value.trim().toUpperCase().replace(" ", "_"));
            } catch (IllegalArgumentException e2) {
                return null;
            }
        }
    }

    public record PromotionResult(List<PromotedStudent> promoted, List<PromotedStudent> graduated, List<String> skipped) {
    }

    public record PromotedStudent(String studentNumber, String name, String fromLevel, String toLevel) {
    }
}
