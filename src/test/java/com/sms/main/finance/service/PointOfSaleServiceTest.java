package com.sms.main.finance.service;

import com.sms.main.finance.entity.PointOfSale;
import com.sms.main.finance.repository.PointOfSaleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class PointOfSaleServiceTest {

    @Mock
    private PointOfSaleRepository repository;

    @InjectMocks
    private PointOfSaleService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testAddPointOfSaleSuccess() {
        PointOfSale pos = new PointOfSale();
        pos.setCode("POS001");
        pos.setAccountName("Main Cashier");
        pos.setAmount(5000.0);

        when(repository.existsByCode("POS001")).thenReturn(false);
        when(repository.save(pos)).thenReturn(pos);

        PointOfSale saved = service.addPointOfSale(pos);

        assertThat(saved.getCode()).isEqualTo("POS001");
        assertThat(saved.getAccountName()).isEqualTo("Main Cashier");
        assertThat(saved.getAmount()).isEqualTo(5000.0);

        verify(repository).existsByCode("POS001");
        verify(repository).save(pos);
    }

    @Test
    void testAddPointOfSaleDuplicateCodeThrowsException() {
        PointOfSale pos = new PointOfSale();
        pos.setCode("POS001");

        when(repository.existsByCode("POS001")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> service.addPointOfSale(pos));

        verify(repository).existsByCode("POS001");
        verify(repository, never()).save(any(PointOfSale.class));
    }

    @Test
    void testRemovePointOfSaleSuccess() {
        when(repository.existsById(1L)).thenReturn(true);

        service.removePointOfSale(1L);

        verify(repository).existsById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void testRemovePointOfSaleNotFoundThrowsException() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> service.removePointOfSale(99L));

        verify(repository).existsById(99L);
        verify(repository, never()).deleteById(anyLong());
    }

}