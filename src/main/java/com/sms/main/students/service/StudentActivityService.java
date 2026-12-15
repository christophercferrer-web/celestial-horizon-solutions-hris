package com.sms.main.students.service;

import com.sms.main.students.dto.StudentActivityListDTO;
import com.sms.main.students.entity.StudentActivity;
import com.sms.main.students.repository.StudentActivityRepository;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class StudentActivityService {
    
    private final StudentActivityRepository repo;

    public StudentActivityService(StudentActivityRepository repo) {
        this.repo = repo;
    }

    public StudentActivity recordActivity(StudentActivity activity) {
        return repo.save(activity);
    }

    public StudentActivity getActivity(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Activity not found"));
    }

    public StudentActivity updateActivity(Long id, StudentActivity activity) {
        StudentActivity existing = getActivity(id);
        activity.setId(existing.getId());
        activity.setActivityDate(existing.getActivityDate());
        return repo.save(activity);
    }

    public Page<StudentActivity> getTimeline(String studentNumber, Pageable pageable) {
        return repo.findByStudentNumberOrderByActivityDateDesc(studentNumber, pageable);
    }

    /**
     * Timeline scoped to a school-year window. Both bounds are inclusive, so the
     * end date is widened to the last instant of that day; otherwise activities
     * logged at, say, 5pm on 31 July would fall outside an end bound of
     * 2027-07-31T00:00 and silently disappear from the last week of the year.
     *
     * <p>A missing bound stays null so the repository treats it as unbounded,
     * letting callers filter by a single date.
     */
    public Page<StudentActivity> getTimeline(String studentNumber,
                                             LocalDate startDate,
                                             LocalDate endDate,
                                             Pageable pageable) {
        return repo.findTimelineByDateRange(
                studentNumber,
                startDate == null ? null : startDate.atStartOfDay(),
                endDate == null ? null : endDate.atTime(LocalTime.MAX),
                pageable);
    }

    public Page<StudentActivityListDTO> getActivityList(String studentName, String level, String section, String activityType,
            String schoolYear, Pageable pageable) {
        return repo.findActivityListByFilters(
                normalize(studentName),
                normalize(level),
                normalize(section),
                normalize(activityType),
                normalize(schoolYear),
                pageable);
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
    
}