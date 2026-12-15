package com.sms.main.people.repository;

import com.sms.main.people.entity.EmployeeDetails;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeDetailsRepository extends JpaRepository<EmployeeDetails, Long> {

    Optional<EmployeeDetails> findByUserId(Long userId);

    List<EmployeeDetails> findByUserIdIn(List<Long> userIds);
}
