package com.sms.main.academics.service;

import com.sms.main.academics.entity.Grade;
import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.Quarter;
import com.sms.main.academics.repository.GradeRepository;
import com.sms.main.shared.entity.Section;
import com.sms.main.students.dto.StudentAverageDTO;
import com.sms.main.students.dto.StudentSubjectGradeDTO;
import com.sms.main.students.entity.Student;
import com.sms.main.students.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@SuppressWarnings("null")
public class GradeService {

    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final InlineGradeService inlineGradeService;

    GradeService(
        GradeRepository gradeRepository, 
        StudentRepository studentRepository,
        InlineGradeService inlineGradeService
    ) {
        this.gradeRepository = gradeRepository;
        this.studentRepository = studentRepository;
        this.inlineGradeService = inlineGradeService;
    }

    // Create
    public Grade saveGrade(Grade grade) {
        return gradeRepository.save(grade);
    }

    public Grade createGradeWithStudentInfo(Grade gradeDetails) {
        // Find student by studentNumber
        Student student = studentRepository.findByStudentNumber(gradeDetails.getStudentNumber())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Populate student info into Grade
        gradeDetails.setStudentName(student.getLastName() + ", " + student.getFirstName());
        gradeDetails.setGender(student.getGender());

        return gradeRepository.save(gradeDetails);
    }

    // Read all
    public Page<Grade> getAllGrades(Pageable pageable, Quarter quarter) {
        return getAllGrades(pageable, quarter, null);
    }

    public Page<Grade> getAllGrades(Pageable pageable, Quarter quarter, String schoolYear) {
        String year = schoolYear == null || schoolYear.isBlank() ? null : schoolYear.trim();
        if (quarter != null && year != null) {
            return gradeRepository.findByFilters(null, null, null, null, quarter, year, pageable);
        }
        if (quarter != null) {
            return gradeRepository.findByQuarter(quarter, pageable);
        }
        if (year != null) {
            return gradeRepository.findBySchoolYearCoalesced(year, pageable);
        }
        return gradeRepository.findAll(pageable);
    }

    public Page<Grade> getGradesByFilters(
        Long teacherId,
        Long subjectId,
        Level level,
        Section section,
        Quarter quarter,
        Pageable pageable) {
        return getGradesByFilters(teacherId, subjectId, level, section, quarter, null, pageable);
    }

    public Page<Grade> getGradesByFilters(
        Long teacherId,
        Long subjectId,
        Level level,
        Section section,
        Quarter quarter,
        String schoolYear,
        Pageable pageable) {
        String year = schoolYear == null || schoolYear.isBlank() ? null : schoolYear.trim();
        return gradeRepository.findByFilters(teacherId, subjectId, level, section, quarter, year, pageable);
    }

    public Page<Grade> getGradesByTeacherAndSubject(
        Long teacherId,
        Long subjectId,
        Level level,
        Section section,
        Quarter quarter,
        Pageable pageable) {
        return getGradesByTeacherAndSubject(teacherId, subjectId, level, section, quarter, null, pageable);
    }

    public Page<Grade> getGradesByTeacherAndSubject(
        Long teacherId,
        Long subjectId,
        Level level,
        Section section,
        Quarter quarter,
        String schoolYear,
        Pageable pageable) {

        if (teacherId == null) {
            throw new RuntimeException("Missing teacher ID for teacher grade query");
        }

        // Always retain teacher ownership while allowing the remaining filters to be optional.
        String year = schoolYear == null || schoolYear.isBlank() ? null : schoolYear.trim();
        return gradeRepository.findByFilters(teacherId, subjectId, level, section, quarter, year, pageable);
    }

    public Optional<Grade> getGradeById(Long id) {
        return gradeRepository.findById(id);
    }

    public Grade partialUpdateGrade(Long id, Map<String, Object> updates) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Grade not found"));

        boolean hasComponentUpdate = updates.keySet().stream()
                .anyMatch(GradeService::isEditableGradeComponent);

        updates.forEach((field, value) -> {
            switch (field) {
                case "descriptor" -> grade.setDescriptor(value.toString());
                case "ww1" -> grade.setWw1(parseDouble(value));
                case "ww2" -> grade.setWw2(parseDouble(value));
                case "ww3" -> grade.setWw3(parseDouble(value));
                case "ww4" -> grade.setWw4(parseDouble(value));
                case "ww5" -> grade.setWw5(parseDouble(value));
                case "ww6" -> grade.setWw6(parseDouble(value));
                case "ww7" -> grade.setWw7(parseDouble(value));
                case "ww8" -> grade.setWw8(parseDouble(value));
                case "ww9" -> grade.setWw9(parseDouble(value));
                case "ww10" -> grade.setWw10(parseDouble(value));
                case "wwtotal" -> grade.setWwtotal(parseDouble(value));
                case "wwps" -> grade.setWwps(parseDouble(value));
                case "wwws" -> grade.setWwws(parseBigDecimal(value));
                case "pt1" -> grade.setPt1(parseDouble(value));
                case "pt2" -> grade.setPt2(parseDouble(value));
                case "pt3" -> grade.setPt3(parseDouble(value));
                case "pt4" -> grade.setPt4(parseDouble(value));
                case "pt5" -> grade.setPt5(parseDouble(value));
                case "pttotal" -> grade.setPttotal(parseDouble(value));
                case "ptps" -> grade.setPtps(parseDouble(value));
                case "ptws" -> grade.setPtws(parseBigDecimal(value));
                case "qa" -> grade.setQa(parseDouble(value));
                case "qaps" -> grade.setQaps(parseDouble(value));
                case "qaws" -> grade.setQaws(parseBigDecimal(value));
                case "initialGrade" -> grade.setInitialGrade(parseBigDecimal(value));
                case "finalGrade" -> grade.setFinalGrade(parseBigDecimal(value));
                default -> throw new RuntimeException("Invalid field: " + field);
            }
        });

        // 🔑 Recalculate WW total
        double wwTotal = 0;
        if (grade.getWw1() != null) wwTotal += grade.getWw1();
        if (grade.getWw2() != null) wwTotal += grade.getWw2();
        if (grade.getWw3() != null) wwTotal += grade.getWw3();
        if (grade.getWw4() != null) wwTotal += grade.getWw4();
        if (grade.getWw5() != null) wwTotal += grade.getWw5();
        if (grade.getWw6() != null) wwTotal += grade.getWw6();
        if (grade.getWw7() != null) wwTotal += grade.getWw7();
        if (grade.getWw8() != null) wwTotal += grade.getWw8();
        if (grade.getWw9() != null) wwTotal += grade.getWw9();
        if (grade.getWw10() != null) wwTotal += grade.getWw10();

        grade.setWwtotal(wwTotal);
        if (grade.getWwps() != null && grade.getWwps() > 0) {
            double wwws = (wwTotal / grade.getWwps()) * 100 * 0.2;
            grade.setWwws(roundTwoDecimals(wwws));
        }

        // 🔑 Recalculate PT total
        double ptTotal = 0;
        if (grade.getPt1() != null) ptTotal += grade.getPt1();
        if (grade.getPt2() != null) ptTotal += grade.getPt2();
        if (grade.getPt3() != null) ptTotal += grade.getPt3();
        if (grade.getPt4() != null) ptTotal += grade.getPt4();
        if (grade.getPt5() != null) ptTotal += grade.getPt5();

        grade.setPttotal(ptTotal);

        // Computer (subject 6) uses a 60% PT weight in Grades 1-6.
        if (grade.getPtps() != null && grade.getPtps() > 0) {
            double ptws = (ptTotal / grade.getPtps()) * 100 * getPerformanceTaskWeight(grade);
            grade.setPtws(roundTwoDecimals(ptws));
        }
        // No possible-point value stored on the row: the grading page syncs PPS
        // from the class-level inline inputs instead of writing it per row, so
        // the weighted score the UI already displayed is kept rather than
        // cleared. Clearing it made the WS column turn into "-" whenever the
        // Reload Grades button recomputed a row. Mirrors the WW branch above.

        // 🔑 Compute QA weighted score
        if (grade.getQa() != null && grade.getQaps() != null && grade.getQaps() > 0) {
            double qaws = (grade.getQa() / grade.getQaps()) * 100 * getQuarterlyAssessmentWeight(grade);
            grade.setQaws(roundTwoDecimals(qaws));
        }
        // Same contract as PT above: QPS is synced from the inline inputs, so a
        // stored weighted score survives when the row itself has no QPS.

        // 🔑 Optionally compute initial/final grade
        if (grade.getWwws() != null && grade.getPtws() != null && grade.getQaws() != null) {
            BigDecimal initial = grade.getWwws()
                    .add(grade.getPtws())
                    .add(grade.getQaws())
                    .setScale(2, RoundingMode.HALF_UP);

            grade.setInitialGrade(initial);

            // Apply transmutation table
            int finalGrade = transmuteGrade(initial.doubleValue());
            grade.setFinalGrade(BigDecimal.valueOf(finalGrade).setScale(2, RoundingMode.HALF_UP));
        }

        if (!hasComponentUpdate) {
            if (updates.containsKey("initialGrade")) {
                grade.setInitialGrade(parseBigDecimal(updates.get("initialGrade")));
            }
            if (updates.containsKey("finalGrade")) {
                grade.setFinalGrade(parseBigDecimal(updates.get("finalGrade")));
            }
        }

        if (grade.getLevel() == Level.GRADE_1 && grade.getFinalGrade() != null) {
            grade.setDescriptor(descriptorForFinalGrade(grade.getFinalGrade()));
        }

        return gradeRepository.save(grade);
    }

    // Recomputes a single row by re-running the normal update path with an empty
    // payload. partialUpdateGrade already recalculates the weighted scores, the
    // initial grade and the transmuted final grade from the stored components, so
    // delegating to it keeps a single source of truth for the calculation rather
    // than duplicating the transmutation table.
    public Grade recomputeGrade(Long id) {
        return partialUpdateGrade(id, Map.of());
    }

    // Recomputes every row matching the filters and reports what changed, so a
    // class can be repaired in one pass instead of row by row.
    public Map<String, Object> recomputeGrades(
            Long teacherId,
            Long subjectId,
            Level level,
            Section section,
            Quarter quarter) {

        List<Grade> before = gradeRepository.findAllForRecompute(
                teacherId, subjectId, level, section, quarter);

        Map<Long, BigDecimal> previousInitials = new HashMap<>();
        Map<Long, BigDecimal> previousFinals = new HashMap<>();
        for (Grade grade : before) {
            previousInitials.put(grade.getId(), grade.getInitialGrade());
            previousFinals.put(grade.getId(), grade.getFinalGrade());
        }

        int changed = 0;
        int repaired = 0;
        int cleared = 0;
        List<Map<String, Object>> changes = new ArrayList<>();

        for (Grade grade : before) {
            Grade saved = recomputeGrade(grade.getId());

            BigDecimal previousInitial = previousInitials.get(saved.getId());
            BigDecimal previousFinal = previousFinals.get(saved.getId());
            boolean initialChanged = !equalsDecimal(previousInitial, saved.getInitialGrade());
            boolean finalChanged = !equalsDecimal(previousFinal, saved.getFinalGrade());
            if (!initialChanged && !finalChanged) {
                continue;
            }

            changed++;
            if (saved.getFinalGrade() == null) {
                cleared++;
            } else {
                repaired++;
            }

            Map<String, Object> change = new LinkedHashMap<>();
            change.put("id", saved.getId());
            change.put("studentNumber", saved.getStudentNumber());
            change.put("level", String.valueOf(saved.getLevel()));
            change.put("section", String.valueOf(saved.getSection()));
            change.put("subject", saved.getSubject());
            change.put("quarter", String.valueOf(saved.getQuarter()));
            change.put("previousInitialGrade", previousInitial);
            change.put("initialGrade", saved.getInitialGrade());
            change.put("previousFinalGrade", previousFinal);
            change.put("finalGrade", saved.getFinalGrade());
            changes.add(change);
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("scanned", before.size());
        summary.put("changed", changed);
        summary.put("repaired", repaired);
        summary.put("cleared", cleared);
        summary.put("changes", changes);
        return summary;
    }

    private boolean equalsDecimal(BigDecimal left, BigDecimal right) {
        if (left == null && right == null) {
            return true;
        }
        if (left == null || right == null) {
            return false;
        }
        return left.compareTo(right) == 0;
    }

    private static boolean isEditableGradeComponent(String field) {
        return field.matches("ww(?:[1-9]|10|ps|total|ws)")
                || field.matches("pt(?:[1-5]|ps|total|ws)")
                || field.equals("qa")
                || field.equals("qaps")
                || field.equals("qaws");
    }

    private String descriptorForFinalGrade(BigDecimal finalGrade) {
        if (finalGrade.compareTo(BigDecimal.valueOf(65)) < 0) return "E";
        if (finalGrade.compareTo(BigDecimal.valueOf(75)) < 0) return "D";
        if (finalGrade.compareTo(BigDecimal.valueOf(80)) < 0) return "C";
        if (finalGrade.compareTo(BigDecimal.valueOf(90)) < 0) return "B";
        return "A";
    }

    private double getPerformanceTaskWeight(Grade grade) {
        return usesSpecialUpperLevelWeights(grade) ? 0.60 : 0.50;
    }

    private double getQuarterlyAssessmentWeight(Grade grade) {
        return usesSpecialUpperLevelWeights(grade) ? 0.20 : 0.30;
    }

    private boolean usesSpecialUpperLevelWeights(Grade grade) {
        return grade.getSubjectId() != null
                && grade.getSubjectId() == 6L
                && (grade.getLevel() == Level.GRADE_1 || grade.getLevel() == Level.GRADE_2
                || grade.getLevel() == Level.GRADE_3 || grade.getLevel() == Level.GRADE_4
                || grade.getLevel() == Level.GRADE_5 || grade.getLevel() == Level.GRADE_6);
    }

    private Double parseDouble(Object value) {
        if (value == null) return null;
        try {
            return Double.valueOf(value.toString());
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid number: " + value);
        }
    }

    private BigDecimal parseBigDecimal(Object value) {
        if (value == null) return null;
        try {
            return new BigDecimal(value.toString());
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid number: " + value);
        }
    }

    private BigDecimal roundTwoDecimals(Double value) {
        if (value == null) return null;
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    private int transmuteGrade(double initial) {
        if (initial >= 99.50) return 100;
        else if (initial >= 98.32) return 99;
        else if (initial >= 97.14) return 98;
        else if (initial >= 95.96) return 97;
        else if (initial >= 94.78) return 96;
        else if (initial >= 93.60) return 95;
        else if (initial >= 92.42) return 94;
        else if (initial >= 91.24) return 93;
        else if (initial >= 90.06) return 92;
        else if (initial >= 88.88) return 91;
        else if (initial >= 87.70) return 90;
        else if (initial >= 86.52) return 89;
        else if (initial >= 85.34) return 88;
        else if (initial >= 84.16) return 87;
        else if (initial >= 82.98) return 86;
        else if (initial >= 81.80) return 85;
        else if (initial >= 80.62) return 84;
        else if (initial >= 79.44) return 83;
        else if (initial >= 78.26) return 82;
        else if (initial >= 77.08) return 81;
        else if (initial >= 75.90) return 80;
        else if (initial >= 74.72) return 79;
        else if (initial >= 73.54) return 78;
        else if (initial >= 72.36) return 77;
        else if (initial >= 71.18) return 76;
        else if (initial >= 70.00) return 75; // Passing threshold
        else if (initial >= 65.34) return 74;
        else if (initial >= 60.67) return 73;
        else if (initial >= 56.01) return 72;
        else if (initial >= 51.34) return 71;
        else if (initial >= 46.67) return 70;
        else if (initial >= 42.01) return 69;
        else if (initial >= 37.34) return 68;
        else if (initial >= 32.68) return 67;
        else if (initial >= 28.01) return 66;
        else if (initial >= 23.35) return 65;
        else if (initial >= 18.68) return 64;
        else if (initial >= 14.01) return 63;
        else if (initial >= 9.35) return 62;
        else if (initial >= 4.68) return 61;
        else return 60; // Minimum grade
    }

    // Update
    public Grade updateGrade(Long id, Grade gradeDetails) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Grade not found"));

        // Update fields
        grade.setTeacherId(gradeDetails.getTeacherId());
        grade.setStudentNumber(gradeDetails.getStudentNumber());
        grade.setStudentName(gradeDetails.getStudentName());
        grade.setGender(gradeDetails.getGender());
        grade.setSubjectId(gradeDetails.getSubjectId());
        grade.setSubject(gradeDetails.getSubject());
        grade.setLevel(gradeDetails.getLevel());
        grade.setSection(gradeDetails.getSection());
        grade.setQuarter(gradeDetails.getQuarter());
        grade.setDescriptor(gradeDetails.getDescriptor());

        grade.setWw1(gradeDetails.getWw1());
        grade.setWw2(gradeDetails.getWw2());
        grade.setWw3(gradeDetails.getWw3());
        grade.setWw4(gradeDetails.getWw4());
        grade.setWw5(gradeDetails.getWw5());
        grade.setWw6(gradeDetails.getWw6());
        grade.setWw7(gradeDetails.getWw7());
        grade.setWw8(gradeDetails.getWw8());
        grade.setWw9(gradeDetails.getWw9());
        grade.setWw10(gradeDetails.getWw10());
        grade.setWwtotal(gradeDetails.getWwtotal());
        grade.setWwps(gradeDetails.getWwps());
        grade.setWwws(gradeDetails.getWwws());

        grade.setPt1(gradeDetails.getPt1());
        grade.setPt2(gradeDetails.getPt2());
        grade.setPt3(gradeDetails.getPt3());
        grade.setPt4(gradeDetails.getPt4());
        grade.setPt5(gradeDetails.getPt5());
        grade.setPttotal(gradeDetails.getPttotal());
        grade.setPtps(gradeDetails.getPtps());
        grade.setPtws(gradeDetails.getPtws());

        grade.setQa(gradeDetails.getQa());
        grade.setQaps(gradeDetails.getQaps());
        grade.setQaws(gradeDetails.getQaws());

        grade.setInitialGrade(gradeDetails.getInitialGrade());
        grade.setFinalGrade(gradeDetails.getFinalGrade());

        return gradeRepository.save(grade);
    }

    public Page<StudentAverageDTO> getAverageGrades(Level level, Section section, Long subjectId, Quarter quarter, String schoolYear, Pageable pageable) {
    if (section != null && subjectId != null) {
        return gradeRepository.findAverageGradesByLevelAndSectionAndSubject(level, section, subjectId, quarter, schoolYear, pageable);
    } else if (section != null) {
        return gradeRepository.findAverageGradesByLevelAndSection(level, section, quarter, schoolYear, pageable);
    } else if (subjectId != null) {
        return gradeRepository.findAverageGradesByLevelAndSubject(level, subjectId, quarter, schoolYear, pageable);
    }
    return gradeRepository.findAverageGradesByLevel(level, quarter, schoolYear, pageable);
}


    public Page<StudentAverageDTO> getAverageGradesByLevel(Level level, Pageable pageable) {
        return gradeRepository.findAverageGradesByLevel(level, null, null, pageable);
    }

    public Page<StudentAverageDTO> getAverageGradesByLevelAndSection(Level level, Section section, Pageable pageable) {
        return gradeRepository.findAverageGradesByLevelAndSection(level, section, null, null, pageable);
    }

    public Page<StudentSubjectGradeDTO> getGradesPerSubject(Level level, Section section, Pageable pageable) {
        if (section != null) {
            return gradeRepository.findGradesByLevelAndSection(level, section, pageable);
        }
        return gradeRepository.findGradesByLevel(level, pageable);
    }

    public Page<StudentSubjectGradeDTO> getGradesPerStudent(String studentNumber, Pageable pageable) {
        return gradeRepository.findGradesByStudentNumber(studentNumber, pageable);
    }

    /**
     * Per-student grades within a single school year. A blank or missing year falls
     * back to the unfiltered lookup.
     */
    public Page<StudentSubjectGradeDTO> getGradesPerStudentAndSchoolYear(
            String studentNumber, String schoolYear, Pageable pageable) {
        return gradeRepository.findGradesByStudentNumberAndSchoolYear(
                studentNumber,
                schoolYear == null || schoolYear.isBlank() ? null : schoolYear.trim(),
                pageable);
    }

    // Delete
    public void deleteGrade(Long id) {
        gradeRepository.deleteById(id);
    }
    
}