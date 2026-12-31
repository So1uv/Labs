package com.clinic.admin;

import com.clinic.admin.dto.DoctorAvailabilityResponse;
import com.clinic.admin.kafka.AppointmentEventProducer;
import com.clinic.admin.model.Appointment;
import com.clinic.admin.model.Patient;
import com.clinic.admin.repository.AppointmentRepository;
import com.clinic.admin.repository.PatientRepository;
import com.clinic.admin.service.AppointmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AppointmentServiceTest {

    @Mock PatientRepository patientRepository;
    @Mock AppointmentRepository appointmentRepository;
    @Mock AppointmentEventProducer eventProducer;
    @Mock RestTemplate restTemplate;

    @InjectMocks AppointmentService service;

    private Patient patient;
    private LocalDateTime time;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Inject doctorServiceUrl via reflection
        try {
            var field = AppointmentService.class.getDeclaredField("doctorServiceUrl");
            field.setAccessible(true);
            field.set(service, "http://localhost:8082");
        } catch (Exception e) { throw new RuntimeException(e); }

        patient = new Patient("Іванов Іван", "+380501234567", "ivan@test.com", "Грип");
        patient.setId(1L);
        time = LocalDateTime.of(2026, 6, 10, 10, 0);
    }

    @Test
    void createAppointment_success() {
        // Arrange
        DoctorAvailabilityResponse avail = new DoctorAvailabilityResponse();
        avail.setDoctorId(1L);
        avail.setDoctorName("Петров П.П.");
        avail.setSpecialization("Терапевт");
        avail.setAvailable(true);

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(restTemplate.getForObject(anyString(), eq(DoctorAvailabilityResponse.class)))
            .thenReturn(avail);
        when(appointmentRepository.findByDoctorIdAndAppointmentTimeAndStatus(any(), any(), any()))
            .thenReturn(List.of());
        when(appointmentRepository.save(any())).thenAnswer(i -> {
            Appointment a = i.getArgument(0);
            a.setId(10L);
            return a;
        });

        // Act
        Appointment result = service.createAppointment(1L, 1L, time);

        // Assert
        assertNotNull(result);
        assertEquals("SCHEDULED", result.getStatus());
        assertEquals("Петров П.П.", result.getDoctorName());
        verify(eventProducer).sendAppointmentScheduled(result);
    }

    @Test
    void createAppointment_timeConflict_throws() {
        // Arrange
        DoctorAvailabilityResponse avail = new DoctorAvailabilityResponse();
        avail.setAvailable(true);
        avail.setDoctorName("Петров П.П.");

        Appointment existing = new Appointment(patient, 1L, "Петров П.П.", "Терапевт", time);
        existing.setId(5L);

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(restTemplate.getForObject(anyString(), eq(DoctorAvailabilityResponse.class)))
            .thenReturn(avail);
        when(appointmentRepository.findByDoctorIdAndAppointmentTimeAndStatus(any(), any(), any()))
            .thenReturn(List.of(existing));

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
            () -> service.createAppointment(1L, 1L, time));
        assertTrue(ex.getMessage().contains("Time conflict"));
        verify(eventProducer, never()).sendAppointmentScheduled(any());
    }

    @Test
    void createAppointment_doctorUnavailable_throws() {
        DoctorAvailabilityResponse avail = new DoctorAvailabilityResponse();
        avail.setAvailable(false);

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(restTemplate.getForObject(anyString(), eq(DoctorAvailabilityResponse.class)))
            .thenReturn(avail);

        RuntimeException ex = assertThrows(RuntimeException.class,
            () -> service.createAppointment(1L, 1L, time));
        assertTrue(ex.getMessage().contains("not available"));
    }

    @Test
    void cancelAppointment_success() {
        Appointment appointment = new Appointment(patient, 1L, "Петров П.П.", "Терапевт", time);
        appointment.setId(10L);
        appointment.setStatus("SCHEDULED");

        when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(any())).thenReturn(appointment);

        service.cancelAppointment(10L);

        assertEquals("CANCELLED", appointment.getStatus());
        verify(eventProducer).sendAppointmentCancelled(appointment);
    }

    @Test
    void createAppointment_doctorServiceDown_proceedsWithoutCheck() {
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(restTemplate.getForObject(anyString(), eq(DoctorAvailabilityResponse.class)))
            .thenThrow(new RuntimeException("Connection refused"));
        when(appointmentRepository.findByDoctorIdAndAppointmentTimeAndStatus(any(), any(), any()))
            .thenReturn(List.of());
        when(appointmentRepository.save(any())).thenAnswer(i -> {
            Appointment a = i.getArgument(0);
            a.setId(20L);
            return a;
        });

        Appointment result = service.createAppointment(1L, 1L, time);
        assertNotNull(result);
        assertEquals("SCHEDULED", result.getStatus());
    }
}
