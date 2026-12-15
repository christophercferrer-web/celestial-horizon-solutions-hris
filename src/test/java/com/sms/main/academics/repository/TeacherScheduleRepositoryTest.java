package com.sms.main.academics.repository;

import com.sms.main.academics.entity.TeacherSchedule;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * A schedule row created before the school_year column existed sits at NULL until
 * teacher-schedule-school-year.sql is run, and that script is manual rather than
 * something the app executes. An exact equality match therefore hid every legacy
 * row and left the schedule list -- and the ranking class list built from it --
 * completely empty. These cover the untagged-row behaviour the COALESCE restores.
 */
@DataJpaTest
class TeacherScheduleRepositoryTest {

    @Autowired
    private TeacherScheduleRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    private TeacherSchedule save(Long teacherId, String schoolYear) {
        TeacherSchedule schedule = new TeacherSchedule();
        schedule.setTeacherId(teacherId);
        schedule.setDayOfWeek(1);
        schedule.setDurationInMinutes(60);
        // Set explicitly so a NULL can be produced on purpose; the entity field
        // initializer would otherwise always stamp the default year.
        schedule.setSchoolYear(schoolYear);
        return repository.saveAndFlush(schedule);
    }

    @Test
    void untaggedRowIsTreatedAsTheDefaultSchoolYear() {
        save(1L, null);

        assertEquals(1, repository.findBySchoolYear("2026-2027", PageRequest.of(0, 10)).getTotalElements());
    }

    @Test
    void untaggedRowIsNotTreatedAsEverySchoolYear() {
        save(1L, null);

        assertEquals(0, repository.findBySchoolYear("2027-2028", PageRequest.of(0, 10)).getTotalElements());
    }

    @Test
    void taggedRowIsReturnedOnlyForItsOwnYear() {
        save(1L, "2027-2028");

        assertEquals(0, repository.findBySchoolYear("2026-2027", PageRequest.of(0, 10)).getTotalElements());
        assertEquals(1, repository.findBySchoolYear("2027-2028", PageRequest.of(0, 10)).getTotalElements());
    }

    @Test
    void untaggedRowIsFoundThroughTheTeacherScopedLookup() {
        save(7L, null);

        List<TeacherSchedule> found = repository.findByTeacherIdAndSchoolYear(7L, "2026-2027");
        assertEquals(1, found.size());
    }

    @Test
    void teacherScopedLookupStillSeparatesTeachers() {
        save(1L, null);
        save(2L, null);

        assertEquals(1, repository.findByTeacherIdAndSchoolYear(1L, "2026-2027").size());
        assertEquals(1, repository.findByTeacherIdAndSchoolYear(2L, "2026-2027").size());
    }
}