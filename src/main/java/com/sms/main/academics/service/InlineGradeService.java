package com.sms.main.academics.service;

import com.sms.main.academics.entity.InlineGrade;
import com.sms.main.academics.entity.Quarter;
import com.sms.main.academics.repository.InlineGradeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InlineGradeService {

    private static final Logger log = LoggerFactory.getLogger(InlineGradeService.class);

    private final InlineGradeRepository repository;

    public InlineGradeService(InlineGradeRepository repository) {
        this.repository = repository;
    }

    public InlineGrade save(InlineGrade grade) {
        // Auto-compute totals before saving.
        // Note: PPS/PS values are separate from the raw total and must be used as
        // the denominator when computing weighted score (WS) on load.
        double wwTotal = safeDouble(grade.getWw1()) + safeDouble(grade.getWw2()) + safeDouble(grade.getWw3()) +
                safeDouble(grade.getWw4()) + safeDouble(grade.getWw5()) + safeDouble(grade.getWw6()) +
                safeDouble(grade.getWw7()) + safeDouble(grade.getWw8()) + safeDouble(grade.getWw9()) +
                safeDouble(grade.getWw10());
        grade.setWwTotal(wwTotal);
        grade.setWwPs(grade.getWwPs() != null ? grade.getWwPs() : wwTotal);
        grade.setWwWs((grade.getWwPs() != null && grade.getWwPs() > 0)
                ? (wwTotal / grade.getWwPs()) * 100 * 0.2
                : 0);

        double ptTotal = safeDouble(grade.getPt1()) + safeDouble(grade.getPt2()) + safeDouble(grade.getPt3()) +
                safeDouble(grade.getPt4()) + safeDouble(grade.getPt5());
        grade.setPtTotal(ptTotal);
        grade.setPtPs(grade.getPtPs() != null ? grade.getPtPs() : ptTotal);
        grade.setPtWs((grade.getPtPs() != null && grade.getPtPs() > 0)
                ? (ptTotal / grade.getPtPs()) * 100 * getPerformanceTaskWeight(grade)
                : 0);

        return repository.save(grade);
    }

        private String normalizeText(String value) {
                if (value == null) {
                        return null;
                }
                String trimmed = value.trim();
                return trimmed.isEmpty() ? null : trimmed;
        }

        /**
         * Resolves the single inline row that represents a class context.
         *
         * <p>Exposed so other services read the <em>same</em> row the page displays.
         * Duplicates can exist, and {@link #getByQuarterId} inserts all-NULL scaffold
         * rows that take the low ids, so "first match" is not the right answer: doing
         * that elsewhere made the weighted-score recompute read an empty row and leave
         * the PT WS column showing "-".
         *
         * <p>Returns {@code null} when no row exists for the context.
         */
        public InlineGrade findClassLevel(String quarter, Long subjectId, String level, String section, Long teacherId) {
                return findByQuarterAndContext(quarter, subjectId, level, section, teacherId);
        }

        private InlineGrade findByQuarterAndContext(String quarter, Long subjectId, String level, String section, Long teacherId) {
                List<InlineGrade> matches = repository.findAllByQuarterAndContext(
                                quarter,
                                subjectId,
                                normalizeText(level),
                                normalizeText(section),
                                teacherId
                );

                if (matches == null || matches.isEmpty()) {
                        return null;
                }

                if (matches.size() > 1) {
                        // Legacy duplicates. Pick the row that actually holds the most
                        // grades rather than simply the lowest id: getByQuarterId
                        // inserts all-NULL scaffold rows, and those take the low ids, so
                        // "lowest id" would favour an empty row over the real marks.
                        InlineGrade richest = matches.get(0);
                        for (InlineGrade candidate : matches) {
                                if (countRecordedGrades(candidate) > countRecordedGrades(richest)) {
                                        richest = candidate;
                                }
                        }

                        log.warn("Found {} inline grade rows for quarter={} subjectId={} teacherId={} level={} section={}; using id {}. Run db/seed/inline-grades-deduplicate.sql to clean up.",
                                        matches.size(), quarter, subjectId, teacherId, level, section, richest.getId());
                        return richest;
                }

                return matches.get(0);
        }

        /**
         * Counts the non-NULL grade inputs on a row, used to pick the most complete
         * duplicate.
         */
        private int countRecordedGrades(InlineGrade grade) {
                Double[] values = {
                                grade.getWw1(), grade.getWw2(), grade.getWw3(), grade.getWw4(), grade.getWw5(),
                                grade.getWw6(), grade.getWw7(), grade.getWw8(), grade.getWw9(), grade.getWw10(),
                                grade.getWwPs(),
                                grade.getPt1(), grade.getPt2(), grade.getPt3(), grade.getPt4(), grade.getPt5(),
                                grade.getPtPs(),
                                grade.getQa(), grade.getQaps()
                };

                int count = 0;
                for (Double value : values) {
                        if (value != null) {
                                count++;
                        }
                }
                return count;
        }

    public InlineGrade update(Long id, InlineGrade updated) {
        InlineGrade existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("InlineGrade not found with id " + id));

        // Update fields
        existing.setStudentNumber(updated.getStudentNumber());
        existing.setStudentName(updated.getStudentName());
        existing.setSubjectId(updated.getSubjectId() != null ? updated.getSubjectId() : existing.getSubjectId());
        existing.setLevel(updated.getLevel() != null ? updated.getLevel() : existing.getLevel());
        existing.setSection(updated.getSection() != null ? updated.getSection() : existing.getSection());
        existing.setTeacherId(updated.getTeacherId() != null ? updated.getTeacherId() : existing.getTeacherId());

        existing.setWw1(updated.getWw1());
        existing.setWw2(updated.getWw2());
        existing.setWw3(updated.getWw3());
        existing.setWw4(updated.getWw4());
        existing.setWw5(updated.getWw5());
        existing.setWw6(updated.getWw6());
        existing.setWw7(updated.getWw7());
        existing.setWw8(updated.getWw8());
        existing.setWw9(updated.getWw9());
        existing.setWw10(updated.getWw10());

        existing.setPt1(updated.getPt1());
        existing.setPt2(updated.getPt2());
        existing.setPt3(updated.getPt3());
        existing.setPt4(updated.getPt4());
        existing.setPt5(updated.getPt5());

        existing.setQa(updated.getQa());
        existing.setQaps(updated.getQaps());

        // Recompute totals if needed. PPS values are intentionally kept separate
        // from totals and are the divisor for the computed WS values.
        double wwTotal = safeDouble(existing.getWw1()) + safeDouble(existing.getWw2()) + safeDouble(existing.getWw3()) +
                safeDouble(existing.getWw4()) + safeDouble(existing.getWw5()) + safeDouble(existing.getWw6()) +
                safeDouble(existing.getWw7()) + safeDouble(existing.getWw8()) + safeDouble(existing.getWw9()) +
                safeDouble(existing.getWw10());
        existing.setWwTotal(wwTotal);
        existing.setWwPs(existing.getWwPs() != null ? existing.getWwPs() : wwTotal);
        existing.setWwWs((existing.getWwPs() != null && existing.getWwPs() > 0)
                ? (wwTotal / existing.getWwPs()) * 100 * 0.2
                : 0);

        double ptTotal = safeDouble(existing.getPt1()) + safeDouble(existing.getPt2()) + safeDouble(existing.getPt3()) +
                safeDouble(existing.getPt4()) + safeDouble(existing.getPt5());
        existing.setPtTotal(ptTotal);
        existing.setPtPs(existing.getPtPs() != null ? existing.getPtPs() : ptTotal);
        existing.setPtWs((existing.getPtPs() != null && existing.getPtPs() > 0)
                ? (ptTotal / existing.getPtPs()) * 100 * getPerformanceTaskWeight(existing)
                : 0);

        return repository.save(existing);
    }

        private double getPerformanceTaskWeight(InlineGrade grade) {
                return usesSpecialUpperLevelWeights(grade) ? 0.60 : 0.50;
        }

        private boolean usesSpecialUpperLevelWeights(InlineGrade grade) {
                if (grade.getSubjectId() == null || grade.getLevel() == null) {
                        return false;
                }
                String level = grade.getLevel().trim().toUpperCase().replace('-', '_').replace(' ', '_');
                return grade.getSubjectId() == 6L
                                && ("GRADE_1".equals(level) || "GRADE_2".equals(level) || "GRADE_3".equals(level)
                                || "GRADE_4".equals(level) || "GRADE_5".equals(level) || "GRADE_6".equals(level));
        }

        public InlineGrade getByQuarterId(Long quarterId) {
                return getByQuarterId(quarterId, null, null, null, null);
        }

        public InlineGrade getByQuarterId(Long quarterId, Long subjectId, String level, String section, Long teacherId) {
                String quarter = mapQuarterIdToQuarter(quarterId);

                InlineGrade existing = findByQuarterAndContext(quarter, subjectId, level, section, teacherId);
                if (existing != null) {
                        return existing;
                }

                InlineGrade grade = new InlineGrade();
                grade.setQuarter(quarter);
                grade.setSubjectId(subjectId);
                grade.setLevel(normalizeText(level));
                grade.setSection(normalizeText(section));
                grade.setTeacherId(teacherId);
                grade.setStudentNumber("INLINE");
                grade.setStudentName("INLINE");
                return save(grade);
        }

        public InlineGrade upsertByQuarterId(Long quarterId, InlineGrade updated) {
                String quarter = mapQuarterIdToQuarter(quarterId);

                Long subjectId = updated.getSubjectId();
                String level = normalizeText(updated.getLevel());
                String section = normalizeText(updated.getSection());
                Long teacherId = updated.getTeacherId();

                InlineGrade target = findByQuarterAndContext(quarter, subjectId, level, section, teacherId);
                if (target == null) {
                        target = new InlineGrade();
                }

                target.setQuarter(quarter);
                target.setSubjectId(subjectId);
                target.setLevel(level);
                target.setSection(section);
                target.setTeacherId(teacherId);
                target.setStudentNumber(updated.getStudentNumber() != null ? updated.getStudentNumber() : "INLINE");
                target.setStudentName(updated.getStudentName() != null ? updated.getStudentName() : "INLINE");

                target.setWw1(updated.getWw1());
                target.setWw2(updated.getWw2());
                target.setWw3(updated.getWw3());
                target.setWw4(updated.getWw4());
                target.setWw5(updated.getWw5());
                target.setWw6(updated.getWw6());
                target.setWw7(updated.getWw7());
                target.setWw8(updated.getWw8());
                target.setWw9(updated.getWw9());
                target.setWw10(updated.getWw10());
                target.setWwPs(updated.getWwPs());

                target.setPt1(updated.getPt1());
                target.setPt2(updated.getPt2());
                target.setPt3(updated.getPt3());
                target.setPt4(updated.getPt4());
                target.setPt5(updated.getPt5());
                target.setPtPs(updated.getPtPs());

                target.setQa(updated.getQa());
                target.setQaps(updated.getQaps());

                return save(target);
        }

        private String mapQuarterIdToQuarter(Long quarterId) {
                if (quarterId == null) {
                        throw new IllegalArgumentException("Quarter id is required");
                }

                return switch (quarterId.intValue()) {
                        case 1 -> "Q1";
                        case 2 -> "Q2";
                        case 3 -> "Q3";
                        case 4 -> "Q4";
                        default -> throw new IllegalArgumentException("Unsupported quarter id: " + quarterId);
                };
        }

    private double safeDouble(Double value) {
        return value == null ? 0 : value;
    }

    public List<InlineGrade> findAll() {
        return repository.findAll();
    }

    public InlineGrade findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

}