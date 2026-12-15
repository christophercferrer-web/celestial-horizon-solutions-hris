package com.sms.main.people.repository;

import com.sms.main.people.entity.CreditDebitReference;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class CreditDebitReferenceRepositoryTest {

    @Autowired
    private CreditDebitReferenceRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    @Test
    void testExistsByAccountCode() {
        CreditDebitReference ref = new CreditDebitReference();
        ref.setAccountCode("SCA-LOAN");
        ref.setAccountName("SCA Loan");

        repository.save(ref);

        assertThat(repository.existsByAccountCode("SCA-LOAN")).isTrue();
        assertThat(repository.existsByAccountCode("NONEXISTENT")).isFalse();
        assertThat(repository.existsByAccountCodeAndIdNot("SCA-LOAN", 99L)).isTrue();
    }
}