package com.sms.main.people.repository;

import com.sms.main.academics.entity.Teacher;
import com.sms.main.people.entity.Payroll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class PayrollRepositoryTest {

    @Autowired
    private PayrollRepository repository;

    @Test
    void repositoryIsNotNull() {
        assertNotNull(repository);
    }

    @Test
    void testFindByUserIdOrderByIdDesc() {
        repository.save(payroll(100L, "Ana Cruz"));
        repository.save(payroll(100L, "John Doe"));
        repository.save(payroll(200L, "Maria Santos"));

        List<Payroll> result = repository.findByUserIdOrderByIdDesc(100L);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getUserId()).isEqualTo(100L);
        assertThat(result.get(0).getEmployeeName()).isEqualTo("John Doe");
    }

    private Payroll payroll(Long userId, String employeeName) {
        Payroll p = new Payroll();
        p.setUserId(userId);
        p.setEmployeeName(employeeName);
        p.setPosition("Teacher");
        p.setSalaryType("Monthly");
        p.setPaymentDate(LocalDate.of(2026, 8, 1));
        p.setGrossPay(30000.0);
        p.setTaxAmount(1000.0);
        p.setNetPay(29000.0);
        p.setAmount(29000.0);
        p.setStatus("Paid");
        return p;
    }
}
