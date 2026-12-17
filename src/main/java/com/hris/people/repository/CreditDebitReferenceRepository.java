package com.hris.people.repository;

import com.hris.people.entity.CreditDebitReference;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreditDebitReferenceRepository extends JpaRepository<CreditDebitReference, Long> {

    boolean existsByAccountCode(String accountCode);

    boolean existsByAccountCodeAndIdNot(String accountCode, Long id);

}