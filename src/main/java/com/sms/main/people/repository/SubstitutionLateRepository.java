package com.sms.main.people.repository;

import com.sms.main.people.entity.SubstitutionLate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubstitutionLateRepository extends JpaRepository<SubstitutionLate, Long> {

    List<SubstitutionLate> findByYearAndMonth(int year, int month);

    Optional<SubstitutionLate> findByUserIdAndYearAndMonth(Long userId, int year, int month);

    List<SubstitutionLate> findByUserIdOrderByYearDescMonthDesc(Long userId);
}
