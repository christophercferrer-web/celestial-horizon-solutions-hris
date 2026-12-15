package com.sms.main.people.repository;

import com.sms.main.people.entity.Leave;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveRepository extends JpaRepository<Leave, Long> {

    Page<Leave> findByUserId(Long userId, Pageable pageable);

    List<Leave> findByUserId(Long userId);

    Page<Leave> findByStatus(String status, Pageable pageable);

    List<Leave> findByStatus(String status);

    Page<Leave> findByStartDateBetween(LocalDate start, LocalDate end, Pageable pageable);

    List<Leave> findByStartDateBetween(LocalDate start, LocalDate end);
}