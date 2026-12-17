package com.hris.people.service;

import com.hris.people.entity.CreditDebitReference;
import com.hris.people.repository.CreditDebitReferenceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreditDebitReferenceServiceTest {

    @Mock
    private CreditDebitReferenceRepository repository;

    @InjectMocks
    private CreditDebitReferenceService service;

    private CreditDebitSampleReference sampleReference;

    @BeforeEach
    void setUp() {
        sampleReference = new CreditDebitSampleReference();
        sampleReference.setId(1L);
        sampleReference.setAccountCode("COMPANY-LOAN");
        sampleReference.setAccountName("COMPANY Loan Reference");
        sampleReference.setStatus("ACTIVE");
    }

    @Test
    void testAddValidReference() {
        CreditDebitReference input = new CreditDebitReference();
        input.setAccountCode("COMPANY-LOAN");
        input.setAccountName("COMPANY Loan Reference");
        input.setStatus("ACTIVE");

        when(repository.existsByAccountCode("COMPANY-LOAN")).thenReturn(false);
        when(repository.save(any(CreditDebitReference.class))).thenReturn(sampleReference);

        CreditDebitReference result = service.add(input);

        assertThat(result.getAccountCode()).isEqualTo("COMPANY-LOAN");
        assertThat(result.getAccountName()).isEqualTo("COMPANY Loan Reference");
        verify(repository).existsByAccountCode("COMPANY-LOAN");
        verify(repository).save(input);
    }

    @Test
    void testAddEmptyAccountCodeThrows() {
        CreditDebitReference input = new CreditDebitReference();
        input.setAccountCode("   ");

        assertThrows(IllegalArgumentException.class, () -> service.add(input));
        verify(repository, never()).save(any());
    }

    @Test
    void testAddDuplicateAccountCodeThrows() {
        CreditDebitReference input = new CreditDebitReference();
        input.setAccountCode("DUP-CODE");

        when(repository.existsByAccountCode("DUP-CODE")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> service.add(input));
        verify(repository, never()).save(any());
    }

    @Test
    void testUpdateValid() {
        CreditDebitReference existing = new CreditDebitReference();
        existing.setId(1L);
        existing.setAccountCode("OLD-CODE");
        existing.setAccountName("Old Name");
        existing.setStatus("ACTIVE");

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByAccountCodeAndIdNot("NEW-CODE", 1L)).thenReturn(false);
        when(repository.save(any(CreditDebitReference.class))).thenReturn(existing);

        Map<String, Object> updates = Map.of(
            "accountCode", "NEW-CODE",
            "accountName", "New Name",
            "status", "INACTIVE"
        );

        CreditDebitReference result = service.update(1L, updates);

        assertThat(result.getAccountCode()).isEqualTo("NEW-CODE");
        assertThat(result.getAccountName()).isEqualTo("New Name");
        assertThat(result.getStatus()).isEqualTo("INACTIVE");
    }

    @Test
    void testUpdateNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.update(99L, Map.of()));
    }

    @Test
    void testUpdateDuplicateAccountCodeThrows() {
        CreditDebitReference existing = new CreditDebitReference();
        existing.setId(1L);
        existing.setAccountCode("OLD-CODE");

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByAccountCodeAndIdNot("NEW-CODE", 1L)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> service.update(1L, Map.of("accountCode", "NEW-CODE")));
    }

    @Test
    void testRemoveFound() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.remove(1L);

        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void testRemoveNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> service.remove(99L));
        verify(repository, never()).deleteById(99L);
    }

    @Test
    void testFindById() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleReference));

        Optional<CreditDebitReference> result = service.findById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getAccountCode()).isEqualTo("COMPANY-LOAN");
    }

    @Test
    void testFindAll() {
        when(repository.findAll(PageRequest.of(0, 10)))
            .thenReturn(new PageImpl<>(java.util.List.of(sampleReference)));

        Page<CreditDebitReference> result = service.findAll(0, 10);

        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    // Helper to avoid naming conflict with the outer class
    static class CreditDebitSampleReference extends CreditDebitReference {
        CreditDebitSampleReference() {}
    }

}