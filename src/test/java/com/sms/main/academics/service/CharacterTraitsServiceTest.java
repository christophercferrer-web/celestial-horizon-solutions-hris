package com.sms.main.academics.service;

import com.sms.main.academics.entity.CharacterTraits;
import com.sms.main.academics.repository.CharacterTraitsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharacterTraitsServiceTest {

    @Mock
    private CharacterTraitsRepository repository;

    @InjectMocks
    private CharacterTraitsService service;

    @Test
    void saveTraits_delegatesToRepository() {
        CharacterTraits t = new CharacterTraits();

        when(repository.save(t)).thenReturn(t);

        CharacterTraits res = service.saveTraits(t);

        assertEquals(t, res);
        verify(repository).save(t);
    }

    @Test
    void getTraitsById_delegatesToRepository() {
        CharacterTraits t = new CharacterTraits();
        when(repository.findById(2L)).thenReturn(Optional.of(t));

        var res = service.getTraitsById(2L);

        assertEquals(t, res);
        verify(repository).findById(2L);
    }
}
