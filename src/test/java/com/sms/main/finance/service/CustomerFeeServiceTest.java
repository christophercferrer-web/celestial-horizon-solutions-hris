package com.sms.main.finance.service;

import com.sms.main.finance.entity.CustomerFee;
import com.sms.main.finance.repository.CustomerFeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CustomerFeeServiceTest {

    @Mock
    private CustomerFeeRepository customerFeeRepository;

    @InjectMocks
    private CustomerFeeService customerFeeService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private CustomerFee existingFee() {
        CustomerFee fee = new CustomerFee();
        fee.setId(7L);
        fee.setSoaNumber("SOA-1");
        fee.setCustomerName("Juan Dela Cruz");
        fee.setParticulars("Field Trip|1|1000.00");
        fee.setUserKey("key-1");
        return fee;
    }

    /**
     * Quantities and prices are editable on the customer statement page, so a
     * well-formed particulars string from the caller must be stored.
     */
    @Test
    void updateStoresWellFormedParticulars() {
        CustomerFee existing = existingFee();
        when(customerFeeRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(customerFeeRepository.save(any(CustomerFee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerFee updates = new CustomerFee();
        updates.setCustomerName("Juan Dela Cruz");
        updates.setParticulars("Field Trip|3|1500.00~Penalty|2|500.00");

        customerFeeService.update(7L, updates, "key-2");

        verify(customerFeeRepository).save(updates);
        assertThat(updates.getParticulars()).isEqualTo("Field Trip|3|1500.00~Penalty|2|500.00");
    }

    @Test
    void updateRejectsParticularsThatAreNotEncoded() {
        CustomerFee existing = existingFee();
        when(customerFeeRepository.findById(7L)).thenReturn(Optional.of(existing));

        CustomerFee updates = new CustomerFee();
        updates.setParticulars("just some free text");

        assertThrows(IllegalArgumentException.class,
                () -> customerFeeService.update(7L, updates, "key-2"));

        // The stored value is left alone rather than overwritten with garbage.
        verify(customerFeeRepository, never()).save(any(CustomerFee.class));
        assertThat(existing.getParticulars()).isEqualTo("Field Trip|1|1000.00");
    }

    @Test
    void updateRejectsParticularsWithNonNumericAmounts() {
        CustomerFee existing = existingFee();
        when(customerFeeRepository.findById(7L)).thenReturn(Optional.of(existing));

        CustomerFee updates = new CustomerFee();
        updates.setParticulars("Field Trip|one thousand|1000.00");

        assertThrows(IllegalArgumentException.class,
                () -> customerFeeService.update(7L, updates, "key-2"));

        verify(customerFeeRepository, never()).save(any(CustomerFee.class));
    }

    @Test
    void updateKeepsStoredParticularsWhenNoneSupplied() {
        CustomerFee existing = existingFee();
        when(customerFeeRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(customerFeeRepository.save(any(CustomerFee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerFee updates = new CustomerFee();
        updates.setCustomerName("Juan Dela Cruz");

        customerFeeService.update(7L, updates, "key-2");

        assertThat(updates.getParticulars()).isEqualTo("Field Trip|1|1000.00");
    }

    @Test
    void updateFailsWhenStatementIsUnknown() {
        when(customerFeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> customerFeeService.update(99L, new CustomerFee(), "key-2"));
    }

    @Test
    void findAll_withSchoolYear_scopesToThatYear() {
        when(customerFeeRepository.searchByFilters(
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.eq("2026-2027"),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.any()))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of()));

        customerFeeService.findAll(0, 10, null, null, "2026-2027", null, null);

        verify(customerFeeRepository).searchByFilters(
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.eq("2026-2027"),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.any());
    }

    /**
     * A blank school year must fall back to the plain search rather than filtering
     * on an empty string, which would match nothing.
     */
    @Test
    void findAll_withBlankSchoolYear_fallsBackToUnfilteredSearch() {
        when(customerFeeRepository.search(org.mockito.ArgumentMatchers.eq("Juan"),
                org.mockito.ArgumentMatchers.any()))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of()));

        customerFeeService.findAll(0, 10, "Juan", null, "   ", null, null);

        verify(customerFeeRepository).search(org.mockito.ArgumentMatchers.eq("Juan"),
                org.mockito.ArgumentMatchers.any());
        verify(customerFeeRepository, never()).searchByFilters(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    /**
     * A POS sale collected during enrollment for the coming year carries that year on
     * the row even though its transaction date precedes the cycle start, so it has to
     * stay in scope for the selected year.
     */
    @Test
    void newStatementDefaultsToCurrentSchoolYear() {
        assertThat(new CustomerFee().getSchoolYear()).isEqualTo("2026-2027");
    }
}