package com.hris.people.repository;

import com.hris.people.entity.CreditDebitReference;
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
        ref.setAccountCode("COMPANY-LOAN");
        ref.setAccountName("COMPANY Loan");

        repository.save(ref);

        assertThat(repository.existsByAccountCode("COMPANY-LOAN")).isTrue();
        assertThat(repository.existsByAccountCode("NONEXISTENT")).isFalse();
        assertThat(repository.existsByAccountCodeAndIdNot("COMPANY-LOAN", 99L)).isTrue();
    }

}