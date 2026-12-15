package com.sms.main.students.service;

import com.sms.main.academics.entity.Level;
import com.sms.main.shared.entity.Section;
import com.sms.main.students.entity.StudentAttendance;
import com.sms.main.students.repository.StudentAttendanceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
@Service
@SuppressWarnings("null")
public class StudentAttendanceService {

    private final StudentAttendanceRepository repository;

    public StudentAttendanceService(StudentAttendanceRepository repository) {
        this.repository = repository;
    }

    public StudentAttendance saveAttendance(StudentAttendance attendance) {
        return repository.save(attendance);
    }

    public Page<StudentAttendance> getAllAttendance(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<StudentAttendance> getAttendanceByTeacherAndFilters(
            Long teacherId, Level level, Section section, Pageable pageable) {
        return getAttendanceByTeacherAndFilters(teacherId, level, section, null, pageable);
    }

    public Page<StudentAttendance> getAttendanceByTeacherAndFilters(
            Long teacherId, Level level, Section section, String schoolYear, Pageable pageable) {
        String year = schoolYear == null || schoolYear.isBlank() ? null : schoolYear.trim();
        if (year != null) {
            return repository.findByTeacherIdAndLevelAndSectionAndSchoolYear(
                    teacherId, level, section, year, pageable);
        }
        return repository.findByTeacherIdAndLevelAndSection(
                teacherId, level, section, pageable);
    }

    public Page<StudentAttendance> getAllAttendance(Pageable pageable, String schoolYear) {
        String year = schoolYear == null || schoolYear.isBlank() ? null : schoolYear.trim();
        if (year != null) {
            return repository.findBySchoolYearCoalesced(year, pageable);
        }
        return repository.findAll(pageable);
    }

    public StudentAttendance getAttendanceById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attendance record not found"));
    }
    
    public Page<StudentAttendance> getAttendanceByStudentNumber(String studentNumber, Pageable pageable) {
        return repository.findByStudentNumber(studentNumber, pageable);
    }

    /**
     * Attendance for one student within a single school year.
     *
     * <p>A blank or missing year falls back to the unfiltered lookup. These records
     * are keyed by school year rather than by a timestamp, so unlike the ledger and
     * activities there is no date window to widen -- the year is the whole key.
     */
    public Page<StudentAttendance> getAttendanceByStudentNumberAndSchoolYear(
            String studentNumber, String schoolYear, Pageable pageable) {
        if (schoolYear == null || schoolYear.isBlank()) {
            return getAttendanceByStudentNumber(studentNumber, pageable);
        }
        return repository.findByStudentNumberAndSchoolYear(studentNumber, schoolYear.trim(), pageable);
    }

    public void deleteAttendance(Long id) {
        repository.deleteById(id);
    }

}