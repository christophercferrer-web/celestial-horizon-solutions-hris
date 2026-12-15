package com.sms.main.academics.repository;

import com.sms.main.academics.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    
}