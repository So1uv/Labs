package com.clinic.doctor;

import com.clinic.doctor.model.Doctor;
import com.clinic.doctor.repository.DoctorRepository;
import com.clinic.doctor.service.DoctorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DoctorServiceTest {

    @Mock DoctorRepository doctorRepository;
    @InjectMocks DoctorService doctorService;

    private Doctor doctor;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        doctor = new Doctor("Петров П.П.", "Терапевт", "+380671111111",
            List.of("09:00", "10:00", "11:00", "14:00"));
        doctor.setId(1L);
    }

    @Test
    void isAvailable_slotExists_returnsTrue() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        LocalDateTime time = LocalDateTime.of(2026, 6, 10, 10, 0);
        assertTrue(doctorService.isAvailable(1L, time));
    }

    @Test
    void isAvailable_slotNotExists_returnsFalse() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        LocalDateTime time = LocalDateTime.of(2026, 6, 10, 12, 0);
        assertFalse(doctorService.isAvailable(1L, time));
    }

    @Test
    void isAvailable_doctorNotFound_returnsFalse() {
        when(doctorRepository.findById(99L)).thenReturn(Optional.empty());
        assertFalse(doctorService.isAvailable(99L, LocalDateTime.now()));
    }

    @Test
    void findById_exists_returnsDoctor() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        Optional<Doctor> result = doctorService.findById(1L);
        assertTrue(result.isPresent());
        assertEquals("Петров П.П.", result.get().getFullName());
    }
}
