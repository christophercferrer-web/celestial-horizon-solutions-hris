package com.sms.main.finance.repository;

import com.sms.main.finance.entity.JournalEntry;
import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, Long> {

    Optional<JournalEntry> findByEntryNumber(String entryNumber);

    Page<JournalEntry> findAllByOrderByEntryDateDesc(Pageable pageable);

    @Query("SELECT e FROM JournalEntry e WHERE " +
           "(:search IS NULL OR :search = '' " +
           " OR LOWER(e.entryNumber) LIKE LOWER(CONCAT('%', :search, '%')) " +
           " OR LOWER(e.memo) LIKE LOWER(CONCAT('%', :search, '%')) " +
           " OR LOWER(e.referenceCode) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:referenceType IS NULL OR :referenceType = '' OR e.referenceType = :referenceType) " +
           "AND (:status IS NULL OR :status = '' OR e.status = :status) " +
           "AND (:startDate IS NULL OR e.entryDate >= :startDate) " +
           "AND (:endDate IS NULL OR e.entryDate <= :endDate) " +
           "ORDER BY e.entryDate DESC, e.id DESC")
    Page<JournalEntry> search(
            @Param("search") String search,
            @Param("referenceType") String referenceType,
            @Param("status") String status,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable);
}

