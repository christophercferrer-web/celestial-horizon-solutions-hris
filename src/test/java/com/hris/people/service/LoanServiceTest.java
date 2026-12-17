package com.hris.people.service;

import com.hris.governance.repository.UserRepository;
import com.hris.people.entity.Loan;
import com.hris.people.repository.LoanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private LoanService service;

    @Test
    void createLoan_defaultsMissingLoanTypeToSca() {
        Loan loan = new Loan();
        loan.setLoanAmount(1000.0);
        loan.setLoanType(null);
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan saved = service.createLoan(loan);

        assertEquals("COMPANY", saved.getLoanType());
        assertEquals("PENDING", saved.getStatus());
        verify(loanRepository).save(loan);
    }

    @Test
    void createLoan_defaultsBlankLoanTypeToSca() {
        Loan loan = new Loan();
        loan.setLoanAmount(500.0);
        loan.setLoanType("   ");
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan saved = service.createLoan(loan);

        assertEquals("COMPANY", saved.getLoanType());
        verify(loanRepository).save(loan);
    }

    @Test
    void createLoan_keepsExplicitlyProvidedLoanType() {
        Loan loan = new Loan();
        loan.setLoanAmount(500.0);
        loan.setLoanType("OTHER");
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan saved = service.createLoan(loan);

        assertEquals("OTHER", saved.getLoanType());
        verify(loanRepository).save(loan);
    }

    @Test
    void createSssLoan_requiresAndNormalizesCategory() {
        Loan loan = new Loan();
        loan.setLoanType("SSS");
        loan.setLoanCategory("salary");
        loan.setLoanAmount(500.0);
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan saved = service.createLoan(loan);

        assertEquals("SALARY", saved.getLoanCategory());
        verify(loanRepository).save(loan);
    }

    @Test
    void createSssLoan_rejectsMissingCategory() {
        Loan loan = new Loan();
        loan.setLoanType("SSS");

        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class, () -> service.createLoan(loan));
    }

    @Test
    void createPagibigLoan_acceptsSalaryAndCalamityCategories() {
        Loan salary = new Loan();
        salary.setLoanType("PAGIBIG");
        salary.setLoanCategory("salary");
        salary.setLoanAmount(500.0);
        Loan calamity = new Loan();
        calamity.setLoanType("PAGIBIG");
        calamity.setLoanCategory("CALAMITY");
        calamity.setLoanAmount(500.0);
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals("SALARY", service.createLoan(salary).getLoanCategory());
        assertEquals("CALAMITY", service.createLoan(calamity).getLoanCategory());
    }

    @Test
    void createPagibigLoanRejectsEmergencyCategory() {
        Loan loan = new Loan();
        loan.setLoanType("PAGIBIG");
        loan.setLoanCategory("EMERGENCY");

        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class, () -> service.createLoan(loan));
    }

    @Test
    void updateLoan_neverResetsStoredLoanType() {
        // The stored record carries a type; the edit form does not manage loan
        // types and may send the field as an explicit null, which must not
        // overwrite what is already on the record.
        Loan existing = new Loan();
        existing.setId(1L);
        existing.setLoanAmount(1000.0);
        existing.setAmountPaid(250.0);
        existing.setLoanType("COMPANY");
        when(loanRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan formPayload = new Loan();
        formPayload.setLoanAmount(1200.0);
        formPayload.setLoanType(null);
        formPayload.setStatus("APPROVED");

        Loan updated = service.updateLoan(1L, formPayload);

        assertEquals("COMPANY", updated.getLoanType());
        assertEquals(1200.0, updated.getLoanAmount());
        assertEquals("APPROVED", updated.getStatus());
        verify(loanRepository).save(existing);
    }

    @Test
    void updateSssLoan_updatesCategoryWithoutChangingLoanType() {
        Loan existing = new Loan();
        existing.setId(1L);
        existing.setLoanType("SSS");
        existing.setLoanCategory("SALARY");
        existing.setLoanAmount(1000.0);
        when(loanRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan formPayload = new Loan();
        formPayload.setLoanAmount(1200.0);
        formPayload.setLoanCategory("Emergency");

        Loan updated = service.updateLoan(1L, formPayload);

        assertEquals("SSS", updated.getLoanType());
        assertEquals("EMERGENCY", updated.getLoanCategory());
        verify(loanRepository).save(existing);
    }

    @Test
    void createLoan_computesRemainingBalanceFromAmounts() {
        Loan loan = new Loan();
        loan.setLoanAmount(1000.0);
        loan.setAmountPaid(400.0);
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan saved = service.createLoan(loan);

        assertEquals(600.0, saved.getRemainingBalance());
        verify(loanRepository).save(loan);
    }

}