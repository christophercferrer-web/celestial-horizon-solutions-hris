package com.sms.main.academics.service;

import com.sms.main.academics.dto.InitialGradeProjection;
import com.sms.main.academics.repository.InitialGradeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InitialGradeServiceTest {

    @Mock
    private InitialGradeRepository repository;

    @InjectMocks
    private InitialGradeService service;

    @Test
    void getAllInitialGrades_mapsProjections() {
        InitialGradeProjection proj = new InitialGradeProjection() {
            public Long getTeacherId() { return 10L; }
            public Long getSubjectId() { return 1L; }
            public String getStudentNumber() { return "SN1"; }
            public String getStudentName() { return "Doe, John"; }
            public String getGender() { return "MALE"; }
            public String getSubject() { return "Math"; }
            public String getLevel() { return "GRADE_1"; }
            public String getSection() { return "RAINBOW"; }
            public String getSchoolYear() { return "2027-2028"; }
            public String getQ1Grade() { return "90"; }
            public String getQ2Grade() { return "91"; }
            public String getQ3Grade() { return "92"; }
            public String getQ4Grade() { return "93"; }
            public String getGeneralAverage() { return "91.5"; }
        };

        when(repository.getInitialGrades(org.mockito.Mockito.isNull(), org.mockito.Mockito.isNull(), org.mockito.Mockito.isNull(), org.mockito.Mockito.isNull(), org.mockito.Mockito.any()))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(java.util.List.of(proj)));

        var page = service.getAllInitialGrades(org.springframework.data.domain.PageRequest.of(0, 10));

        assertEquals(1, page.getTotalElements());
        var ig = page.getContent().get(0);
        assertEquals("SN1", ig.getStudentNumber());
        assertEquals("2027-2028", ig.getSchoolYear());
        verify(repository).getInitialGrades(org.mockito.Mockito.isNull(), org.mockito.Mockito.isNull(), org.mockito.Mockito.isNull(), org.mockito.Mockito.isNull(), org.mockito.Mockito.any());
    }

    @Test
    void getAllInitialGrades_keepsDefaultSchoolYearWhenProjectionHasNone() {
        InitialGradeProjection proj = new InitialGradeProjection() {
            public Long getTeacherId() { return 10L; }
            public Long getSubjectId() { return 1L; }
            public String getStudentNumber() { return "SN1"; }
            public String getStudentName() { return "Doe, John"; }
            public String getGender() { return "MALE"; }
            public String getSubject() { return "Math"; }
            public String getLevel() { return "GRADE_1"; }
            public String getSection() { return "RAINBOW"; }
            public String getSchoolYear() { return null; }
            public String getQ1Grade() { return "90"; }
            public String getQ2Grade() { return "91"; }
            public String getQ3Grade() { return "92"; }
            public String getQ4Grade() { return "93"; }
            public String getGeneralAverage() { return "91.5"; }
        };

        when(repository.getInitialGrades(org.mockito.Mockito.isNull(), org.mockito.Mockito.isNull(), org.mockito.Mockito.isNull(), org.mockito.Mockito.isNull(), org.mockito.Mockito.any()))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(java.util.List.of(proj)));

        var page = service.getAllInitialGrades(org.springframework.data.domain.PageRequest.of(0, 10));

        // A grade row with no school year falls back to the entity default
        // instead of surfacing a blank value.
        assertEquals("2026-2027", page.getContent().get(0).getSchoolYear());
    }
}
