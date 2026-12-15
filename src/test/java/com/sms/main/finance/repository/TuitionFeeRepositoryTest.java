package com.sms.main.finance.repository;

import com.sms.main.academics.entity.Grade;
import com.sms.main.finance.entity.TuitionFee;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TuitionFeeRepositoryTest {

    @Autowired
    private TuitionFeeRepository tuitionFeeRepository;

    private TuitionFee createFee(String level, String frequency, double payable, double installment, double total) {
        TuitionFee fee = new TuitionFee();
        fee.setLevel(level);
        fee.setFrequency(frequency);
        fee.setPayableAmount(payable);
        fee.setInstallmentAmount(installment);
        fee.setTotalAmount(total);
        return tuitionFeeRepository.save(fee);
    }

    @Test
    void testFindByLevelAndFrequency() {
        // Arrange
        createFee("Grade 1", "Monthly", 1000.0, 500.0, 1000.0);
        createFee("Grade 2", "Quarterly", 4000.0, 2000.0, 4000.0);

        // Act
        Optional<TuitionFee> feeOpt = tuitionFeeRepository.findByLevelAndFrequency("Grade 1", "Monthly");

        // Assert
        assertThat(feeOpt).isPresent();
        TuitionFee fee = feeOpt.get();
        assertThat(fee.getPayableAmount()).isEqualTo(1000.0);
        assertThat(fee.getFrequency()).isEqualTo("Monthly");
        assertThat(fee.getLevel()).isEqualTo("Grade 1");
    }

    @Test
    void testFindByLevelAndFrequencyNotFound() {
        // Arrange
        createFee("Grade 3", "Annual", 12000.0, 6000.0, 12000.0);

        // Act
        Optional<TuitionFee> feeOpt = tuitionFeeRepository.findByLevelAndFrequency("Grade 1", "Monthly");

        // Assert
        assertThat(feeOpt).isNotPresent();
    }
    
}