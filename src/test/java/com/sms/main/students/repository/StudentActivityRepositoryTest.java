package com.sms.main.students.repository;

import com.sms.main.students.dto.StudentActivityListDTO;
import com.sms.main.students.entity.Student;
import com.sms.main.students.entity.StudentActivity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * An activity row created before the school_year column existed sits at NULL until
 * student-activities-school-year.sql is run, and that script is manual rather than
 * something the app executes. An exact equality match would therefore match nothing
 * and leave the activity list empty. These cover the untagged-row behaviour the
 * COALESCE restores, and that it composes with the other filters.
 */
@DataJpaTest
class StudentActivityRepositoryTest {

    @Autowired
    private StudentActivityRepository repository;

    private final PageRequest page = PageRequest.of(0, 10);

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    private StudentActivity save(String studentNumber, String schoolYear) {
        StudentActivity activity = new StudentActivity();
        activity.setStudentNumber(studentNumber);
        activity.setStudentName("Student " + studentNumber);
        activity.setActivityType("Library");
        // Set explicitly so a NULL can be produced on purpose; the entity field
        // initializer would otherwise always stamp the default year.
        activity.setSchoolYear(schoolYear);
        return repository.saveAndFlush(activity);
    }

    private Page<StudentActivityListDTO> list(String schoolYear) {
        return repository.findActivityListByFilters(null, null, null, null, schoolYear, page);
    }

    @Test
    void untaggedRowIsTreatedAsTheDefaultSchoolYear() {
        save("S-001", null);

        assertEquals(1, list("2026-2027").getTotalElements());
    }

    @Test
    void untaggedRowIsNotTreatedAsEverySchoolYear() {
        save("S-001", null);

        assertEquals(0, list("2027-2028").getTotalElements());
    }

    @Test
    void taggedRowIsReturnedOnlyForItsOwnYear() {
        save("S-001", "2027-2028");

        assertEquals(0, list("2026-2027").getTotalElements());
        assertEquals(1, list("2027-2028").getTotalElements());
    }

    @Test
    void missingSchoolYearStillMeansNoFilter() {
        save("S-001", null);
        save("S-002", "2027-2028");

        // A caller that passes no year must keep seeing every row, tagged or not.
        assertEquals(2, list(null).getTotalElements());
    }

    @Test
    void schoolYearComposesWithTheOtherFilters() {
        save("S-001", null);
        save("S-002", null);
        save("S-003", "2027-2028");

        // Year plus activity type must intersect rather than widen the result.
        assertEquals(2, repository.findActivityListByFilters(
                null, null, null, "Library", "2026-2027", page).getTotalElements());
        // The name filter narrows further still, within the same year.
        assertEquals(1, repository.findActivityListByFilters(
                "S-001", null, null, "Library", "2026-2027", page).getTotalElements());
        // S-003 belongs to the other year, so the year filter keeps it out even
        // though its name and type match.
        assertEquals(0, repository.findActivityListByFilters(
                "S-003", null, null, "Library", "2026-2027", page).getTotalElements());
    }

    @Test
    void entityStampsNewRowsWithTheCurrentSchoolYear() {
        assertEquals("2026-2027", new StudentActivity().getSchoolYear());
    }
}
