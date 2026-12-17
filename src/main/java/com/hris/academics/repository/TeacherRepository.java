package com.hris.academics.repository;

import com.hris.academics.entity.Teacher;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    Optional<Teacher> findByUserId(Long userId);

    Page<Teacher> findAllByUserId(Long userId, Pageable pageable);

}