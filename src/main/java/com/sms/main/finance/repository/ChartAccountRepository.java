package com.sms.main.finance.repository;

import com.sms.main.finance.entity.ChartAccount;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChartAccountRepository extends JpaRepository<ChartAccount, Long> {

    Optional<ChartAccount> findByCode(String code);

    List<ChartAccount> findByIsActiveTrue();

    List<ChartAccount> findByAccountType(String accountType);

    boolean existsByCode(String code);
}
