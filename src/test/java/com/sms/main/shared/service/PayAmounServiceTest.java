package com.sms.main.shared.service;

import com.sms.main.academics.entity.Grade;
import com.sms.main.people.entity.PayAmount;
import com.sms.main.people.repository.PayAmountRepository;
import com.sms.main.people.service.PayAmountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class PayAmountServiceTest {

    @Mock
    private PayAmountRepository repo;

    @InjectMocks
    private PayAmountService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private PayAmount createPayAmount(Long id, String level) {
        PayAmount p = new PayAmount();
        p.setId(id);
        p.setLevel(level);
        p.setPayInterval("Monthly");
        p.setPayUponEnrollment(1000.0);
        p.setInstallmentAmount(500.0);
        p.setTotalAmount(1500.0);
        return p;
    }

    @Test
    void testCreate() {
        PayAmount p = createPayAmount(null, "Grade 1");
        PayAmount saved = createPayAmount(1L, "Grade 1");

        when(repo.save(p)).thenReturn(saved);

        PayAmount result = service.create(p);

        assertThat(result.getId()).isEqualTo(1L);
        verify(repo).save(p);
    }

    @Test
    void testGetAll() {
        List<PayAmount> list = Arrays.asList(
                createPayAmount(1L, "Grade 1"),
                createPayAmount(2L, "Grade 2")
        );

        when(repo.findAll()).thenReturn(list);

        List<PayAmount> result = service.getAll();

        assertThat(result).hasSize(2);
        verify(repo).findAll();
    }

    @Test
    void testGetById() {
        PayAmount p = createPayAmount(1L, "Grade 1");
        when(repo.findById(1L)).thenReturn(Optional.of(p));

        PayAmount result = service.getById(1L);

        assertThat(result.getLevel()).isEqualTo("Grade 1");
        verify(repo).findById(1L);
    }

    @Test
    void testUpdate() {
        PayAmount existing = createPayAmount(1L, "Grade 1");
        PayAmount updateData = createPayAmount(null, "Grade 2");

        when(repo.findById(1L)).thenReturn(Optional.of(existing));
        when(repo.save(existing)).thenReturn(existing);

        PayAmount result = service.update(1L, updateData);

        assertThat(result.getLevel()).isEqualTo("Grade 2");
        assertThat(result.getInstallmentAmount()).isEqualTo(500.0);
        verify(repo).findById(1L);
        verify(repo).save(existing);
    }

    @Test
    void testDelete() {
        service.delete(1L);
        verify(repo).deleteById(1L);
    }
    
}