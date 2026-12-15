package com.sms.main.people.repository;

import com.sms.main.people.entity.DisciplinaryAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DisciplinaryActionRepository extends JpaRepository<DisciplinaryAction, Long> {

    Page<DisciplinaryAction> findByUserId(Long userId, Pageable pageable);
}