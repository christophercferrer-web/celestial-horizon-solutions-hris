package com.sms.main.academics.service;

import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.TeacherSchedule;
import com.sms.main.academics.repository.TeacherScheduleRepository;
import com.sms.main.shared.entity.Section;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Service
@SuppressWarnings("null")
public class TeacherScheduleService {

    private final TeacherScheduleRepository scheduleRepository;

    public TeacherScheduleService(TeacherScheduleRepository scheduleRepository) {
        this.scheduleRepository = scheduleRepository;
    }

    public TeacherSchedule saveSchedule(TeacherSchedule schedule) {
        return scheduleRepository.save(schedule);
    }

    public Page<TeacherSchedule> getAllSchedules(Pageable pageable) {
        return scheduleRepository.findAll(pageable);
    }

    /**
     * Schedule list scoped to a single school year. A blank or missing year falls
     * back to the unfiltered listing.
     */
    public Page<TeacherSchedule> getAllSchedulesBySchoolYear(String schoolYear, Pageable pageable) {
        if (schoolYear == null || schoolYear.isBlank()) {
            return getAllSchedules(pageable);
        }
        return scheduleRepository.findBySchoolYear(schoolYear.trim(), pageable);
    }

    public Optional<TeacherSchedule> getScheduleById(Long id) {
        return scheduleRepository.findById(id);
    }

    public List<TeacherSchedule> getSchedulesByLevelAndSection(Level level, Section section) {
        String strLevel = String.valueOf(level);
        String strSection = String.valueOf(section);
        return scheduleRepository.findScheduleByLevelAndSection(strLevel, strSection);
    }

    public List<TeacherSchedule> getSchedulesByTeacherId(Long teacherId) {
        return scheduleRepository.findByTeacherId(teacherId);
    }

    /**
     * A teacher's own schedule for one school year. A blank or missing year falls
     * back to the unfiltered lookup.
     */
    public List<TeacherSchedule> getSchedulesByTeacherIdAndSchoolYear(Long teacherId, String schoolYear) {
        if (schoolYear == null || schoolYear.isBlank()) {
            return getSchedulesByTeacherId(teacherId);
        }
        return scheduleRepository.findByTeacherIdAndSchoolYear(teacherId, schoolYear.trim());
    }

    public TeacherSchedule updateSchedule(Long id, TeacherSchedule schedule) {
        schedule.setId(id);
        return scheduleRepository.save(schedule);
    }

    public void deleteSchedule(Long id) {
        scheduleRepository.deleteById(id);
    }

}