package com.sms.main.academics.service;

import com.sms.main.academics.entity.InlineGrade;
import com.sms.main.academics.repository.InlineGradeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InlineGradeServiceTest {

    @Mock
    private InlineGradeRepository repository;

    @InjectMocks
    private InlineGradeService service;

    @Test
    void save_usesPpsValueWhenComputingPtWeightedScore() {
        InlineGrade grade = new InlineGrade();
        grade.setWw1(0.0);
        grade.setWw2(0.0);
        grade.setWw3(0.0);
        grade.setWw4(0.0);
        grade.setWw5(0.0);
        grade.setWw6(0.0);
        grade.setWw7(0.0);
        grade.setWw8(0.0);
        grade.setWw9(0.0);
        grade.setWw10(0.0);
        grade.setPt1(10.0);
        grade.setPt2(8.0);
        grade.setPt3(8.0);
        grade.setPt4(5.0);
        grade.setPt5(5.0);
        grade.setPtPs(50.0);

        when(repository.save(any(InlineGrade.class))).thenAnswer(inv -> inv.getArgument(0));

        InlineGrade saved = service.save(grade);

        assertEquals(36.0, saved.getPtTotal());
        assertEquals(36.0, saved.getPtWs());
    }

    @Test
    void save_usesSixtyPercentPtWeightForGradeOneComputer() {
        InlineGrade grade = new InlineGrade();
        grade.setSubjectId(6L);
        grade.setLevel("GRADE_1");
        grade.setPt1(45.0);
        grade.setPtPs(50.0);

        when(repository.save(any(InlineGrade.class))).thenAnswer(inv -> inv.getArgument(0));

        InlineGrade saved = service.save(grade);

        assertEquals(45.0, saved.getPtTotal());
        assertEquals(54.0, saved.getPtWs());
    }

    @Test
    void save_keepsDefaultPtWeightForOtherSubjects() {
        InlineGrade grade = new InlineGrade();
        grade.setSubjectId(9L);
        grade.setLevel("GRADE_4");
        grade.setPt1(45.0);
        grade.setPtPs(50.0);

        when(repository.save(any(InlineGrade.class))).thenAnswer(inv -> inv.getArgument(0));

        InlineGrade saved = service.save(grade);

        assertEquals(45.0, saved.getPtTotal());
        assertEquals(45.0, saved.getPtWs());
    }
}
