package com.sms.main.finance.service;

import com.sms.main.finance.entity.AccountType;
import com.sms.main.finance.entity.ChartAccount;
import com.sms.main.finance.repository.ChartAccountRepository;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChartAccountServiceTest {

    @Mock
    private ChartAccountRepository repository;

    @InjectMocks
    private ChartAccountService service;

    private ChartAccount sample(String code, String name) {
        ChartAccount a = new ChartAccount();
        a.setId(1L);
        a.setCode(code);
        a.setName(name);
        a.setAccountType(AccountType.ASSET);
        a.setIsActive(true);
        return a;
    }

    @Test
    void testCreateAccount() {
        when(repository.existsByCode("1000")).thenReturn(false);
        when(repository.save(any(ChartAccount.class))).thenAnswer(inv -> inv.getArgument(0));
        ChartAccount result = service.createAccount(sample("1000", "Cash on Hand"));
        assertEquals("1000", result.getCode());
    }

    @Test
    void testCreateAccountDuplicateCode() {
        when(repository.existsByCode("1000")).thenReturn(true);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.createAccount(sample("1000", "Cash")));
        assertTrue(ex.getMessage().contains("already exists"));
    }

    @Test
    void testCreateAccountBlankCode() {
        ChartAccount a = sample("  ", "Cash");
        assertThrows(RuntimeException.class, () -> service.createAccount(a));
    }

    @Test
    void testCreateAccountNullType() {
        ChartAccount a = sample("1000", "Cash");
        a.setAccountType(null);
        assertThrows(RuntimeException.class, () -> service.createAccount(a));
    }

    @Test
    void testUpdateAccount() {
        ChartAccount existing = sample("1000", "Cash");
        when(repository.findById(1L)).thenReturn(java.util.Optional.of(existing));
        when(repository.save(any(ChartAccount.class))).thenAnswer(inv -> inv.getArgument(0));
        ChartAccount updated = sample("1000", "Cash Updated");
        ChartAccount result = service.updateAccount(1L, updated);
        assertEquals("Cash Updated", result.getName());
    }

    @Test
    void testUpdateAccountNotFound() {
        when(repository.findById(99L)).thenReturn(java.util.Optional.empty());
        assertThrows(RuntimeException.class, () -> service.updateAccount(99L, sample("1000", "Cash")));
    }

    @Test
    void testDeleteAccount() {
        when(repository.existsById(1L)).thenReturn(true);
        service.deleteAccount(1L);
        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteAccountNotFound() {
        when(repository.existsById(99L)).thenReturn(false);
        assertThrows(RuntimeException.class, () -> service.deleteAccount(99L));
    }
}
