package com.sms.main.people.repository;

import com.sms.main.people.entity.EmployeeLate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeLateRepository extends JpaRepository<EmployeeLate, Long> {

    List<EmployeeLate> findByYearAndMonth(int year, int month);

    Optional<EmployeeLate> findByUserIdAndYearAndMonth(Long userId, int year, int month);

    List<EmployeeLate> findByUserIdOrderByYearDescMonthDesc(Long userId);
}
