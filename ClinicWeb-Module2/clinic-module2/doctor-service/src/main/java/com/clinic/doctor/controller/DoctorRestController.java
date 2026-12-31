package com.clinic.doctor.controller;

import com.clinic.doctor.model.Doctor;
import com.clinic.doctor.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/doctors")
public class DoctorRestController {

    @Autowired
    private DoctorService doctorService;

    @GetMapping
    public List<Doctor> getAll() {
        return doctorService.getAllDoctors();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Doctor> getById(@PathVariable Long id) {
        return doctorService.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<Map<String, Object>> checkAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime time) {

        Optional<Doctor> opt = doctorService.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        Doctor doctor = opt.get();
        boolean available = doctorService.isAvailable(id, time);

        Map<String, Object> response = new HashMap<>();
        response.put("doctorId", id);
        response.put("doctorName", doctor.getFullName());
        response.put("specialization", doctor.getSpecialization());
        response.put("available", available);
        response.put("requestedTime", time.toString());

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public Doctor create(@RequestBody Doctor doctor) {
        return doctorService.save(doctor);
    }
}
