package com.sms.main.people.repository;

import com.sms.main.people.entity.EmployeeAttendance;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeAttendanceRepository extends JpaRepository<EmployeeAttendance, Long> {

    Page<EmployeeAttendance> findByYearAndMonth(int year, int month, Pageable pageable);

    List<EmployeeAttendance> findByYearAndMonth(int year, int month);

    List<EmployeeAttendance> findByUserIdAndYearAndMonth(Long userId, int year, int month);

    List<EmployeeAttendance> findByUserIdAndYearBetweenOrderByYearAscMonthAsc(
            Long userId, int startYear, int endYear);
}