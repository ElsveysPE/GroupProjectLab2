package org.elsveys.service.mongo;

import org.elsveys.document.UAL;
import org.elsveys.repository.mongo.UALRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UALServiceTest {

    @Mock
    private UALRepository ualRepository;

    @InjectMocks
    private UALService ualService;

    private UAL testUAL;

    @BeforeEach
    void setUp() {
        testUAL = new UAL();
        testUAL.setUserId(1);
        testUAL.setTimestamp(LocalDateTime.now());
    }

    @Test
    void getUALbyUserId_ShouldReturnList() {
        when(ualRepository.findByUserId(1)).thenReturn(Arrays.asList(testUAL));

        List<UAL> result = ualService.getUALbyUserId(1);

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getUserId());
    }

    @Test
    void getUALbyUserId_WhenNone_ShouldReturnEmptyList() {
        when(ualRepository.findByUserId(99)).thenReturn(Arrays.asList());

        List<UAL> result = ualService.getUALbyUserId(99);

        assertTrue(result.isEmpty());
    }

    @Test
    void createUAL_ShouldSaveAndReturn() {
        when(ualRepository.save(any(UAL.class))).thenReturn(testUAL);

        UAL result = ualService.createUAL(testUAL);

        assertNotNull(result);
        assertEquals(1, result.getUserId());
        verify(ualRepository, times(1)).save(testUAL);
    }
}
