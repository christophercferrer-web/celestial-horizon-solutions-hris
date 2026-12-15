package com.sms.main.people.repository;

import com.sms.main.people.entity.CreditDebitReference;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreditDebitReferenceRepository extends JpaRepository<CreditDebitReference, Long> {

    boolean existsByAccountCode(String accountCode);

    boolean existsByAccountCodeAndIdNot(String accountCode, Long id);

}