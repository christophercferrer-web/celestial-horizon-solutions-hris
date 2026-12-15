package com.sms.main.governance.repository;

import com.sms.main.governance.entity.SchoolEvent;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SchoolEventRepository extends JpaRepository<SchoolEvent, Long> {

    Page<SchoolEvent> findBySchoolYear(String schoolYear, Pageable pageable);

    Page<SchoolEvent> findByEventNameContainingIgnoreCase(String eventName, Pageable pageable);

    Page<SchoolEvent> findBySchoolYearAndEventNameContainingIgnoreCase(
            String schoolYear, String eventName, Pageable pageable);

    @Query("SELECT DISTINCT e.schoolYear FROM SchoolEvent e WHERE e.schoolYear IS NOT NULL ORDER BY e.schoolYear DESC")
    List<String> findDistinctSchoolYears();

    long countBySchoolYear(String schoolYear);
}
