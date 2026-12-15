package com.sms.main.people.repository;

import com.sms.main.people.entity.PayrollLineItem;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class PayrollLineItemRepositoryTest {

    @Autowired
    private PayrollLineItemRepository payrollLineItemRepository;

    @Test
    void testFindByPayrollIdOrderByIdAsc() {
        PayrollLineItem salary = new PayrollLineItem();
        salary.setPayrollId(100L);
        salary.setItemName("Basic Salary");
        salary.setEntryType("CREDIT");
        salary.setAmount(20000.0);

        PayrollLineItem tax = new PayrollLineItem();
        tax.setPayrollId(100L);
        tax.setItemName("Withholding Tax");
        tax.setEntryType("DEBIT");
        tax.setAmount(175.05);

        payrollLineItemRepository.save(salary);
        payrollLineItemRepository.save(tax);

        List<PayrollLineItem> items = payrollLineItemRepository.findByPayrollIdOrderByIdAsc(100L);

        assertThat(items).hasSize(2);
        assertThat(items.get(0).getItemName()).isEqualTo("Basic Salary");
        assertThat(items.get(1).getEntryType()).isEqualTo("DEBIT");
    }
}
