package com.clinic.admin.service;

import com.clinic.admin.dto.DoctorAvailabilityResponse;
import com.clinic.admin.kafka.AppointmentEventProducer;
import com.clinic.admin.model.Appointment;
import com.clinic.admin.model.Patient;
import com.clinic.admin.repository.AppointmentRepository;
import com.clinic.admin.repository.PatientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {

    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private AppointmentEventProducer eventProducer;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${doctor.service.url:http://localhost:8082}")
    private String doctorServiceUrl;

    public Appointment createAppointment(Long patientId, Long doctorId,
                                         LocalDateTime time) {
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new RuntimeException("Patient not found: " + patientId));

        // Check doctor availability via REST
        String url = doctorServiceUrl + "/api/doctors/" + doctorId
                     + "/availability?time=" + time;
        DoctorAvailabilityResponse availability;
        try {
            availability = restTemplate.getForObject(url, DoctorAvailabilityResponse.class);
        } catch (Exception e) {
            log.warn("Doctor service unavailable, proceeding without check: {}", e.getMessage());
            availability = null;
        }

        if (availability != null && !availability.isAvailable()) {
            throw new RuntimeException("Doctor is not available at " + time);
        }

        String doctorName = (availability != null) ? availability.getDoctorName() : "Unknown";
        String specialization = (availability != null) ? availability.getSpecialization() : "Unknown";

        // Check time conflict in local appointments
        List<Appointment> conflicts = appointmentRepository
            .findByDoctorIdAndAppointmentTimeAndStatus(doctorId, time, "SCHEDULED");
        if (!conflicts.isEmpty()) {
            throw new RuntimeException("Time conflict: doctor already has appointment at " + time);
        }

        Appointment appointment = new Appointment(patient, doctorId, doctorName,
                                                   specialization, time);
        appointmentRepository.save(appointment);

        // Send Kafka event
        eventProducer.sendAppointmentScheduled(appointment);
        return appointment;
    }

    public void cancelAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
            .orElseThrow(() -> new RuntimeException("Appointment not found: " + appointmentId));
        appointment.setStatus("CANCELLED");
        appointmentRepository.save(appointment);
        eventProducer.sendAppointmentCancelled(appointment);
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }
}
