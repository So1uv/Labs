package com.clinic.doctor.service;

import com.clinic.doctor.model.Doctor;
import com.clinic.doctor.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public Optional<Doctor> findById(Long id) {
        return doctorRepository.findById(id);
    }

    public boolean isAvailable(Long doctorId, LocalDateTime requestedTime) {
        Optional<Doctor> opt = doctorRepository.findById(doctorId);
        if (opt.isEmpty()) return false;
        Doctor doctor = opt.get();
        String slotKey = String.format("%02d:%02d", requestedTime.getHour(), requestedTime.getMinute());
        return doctor.getAvailableSlots() != null && doctor.getAvailableSlots().contains(slotKey);
    }

    public Doctor save(Doctor doctor) {
        return doctorRepository.save(doctor);
    }
}
