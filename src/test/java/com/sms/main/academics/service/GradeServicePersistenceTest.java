package com.sms.main.academics.service;

import com.sms.main.academics.entity.Grade;
import com.sms.main.academics.repository.GradeRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
// GradeService now also depends on InlineGradeService, so both services must
// be imported for the slice to build GradeService's constructor.
@Import({GradeService.class, InlineGradeService.class})
class GradeServicePersistenceTest {

    @Autowired
    private GradeService service;

    @Autowired
    private GradeRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void partialUpdateGradePersistsDisplayedFinalGradeForNextPageLoad() {
        Grade grade = new Grade();
        grade.setWwws(new BigDecimal("45.00"));
        grade.setPtws(new BigDecimal("27.00"));
        grade.setQaws(new BigDecimal("27.00"));
        Grade savedGrade = repository.saveAndFlush(grade);

        service.partialUpdateGrade(savedGrade.getId(), Map.of(
                "initialGrade", 90.40,
                "finalGrade", 92));
        entityManager.flush();
        entityManager.clear();

        Grade reloadedGrade = repository.findById(savedGrade.getId()).orElseThrow();
        assertEquals(0, new BigDecimal("90.40").compareTo(reloadedGrade.getInitialGrade()));
        assertEquals(0, new BigDecimal("92.00").compareTo(reloadedGrade.getFinalGrade()));
        // Rows never carry per-row PPS/QPS, so the recompute must leave the
        // weighted scores intact for the next page load instead of nulling the
        // WS columns on the grading table.
        assertEquals(0, new BigDecimal("45.00").compareTo(reloadedGrade.getWwws()));
        assertEquals(0, new BigDecimal("27.00").compareTo(reloadedGrade.getPtws()));
        assertEquals(0, new BigDecimal("27.00").compareTo(reloadedGrade.getQaws()));
    }
}
