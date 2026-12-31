package com.clinic.admin.repository;

import com.clinic.admin.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDoctorIdAndAppointmentTimeBetween(
            Long doctorId, LocalDateTime from, LocalDateTime to);
    List<Appointment> findByDoctorIdAndAppointmentTimeAndStatus(
            Long doctorId, LocalDateTime time, String status);
}
