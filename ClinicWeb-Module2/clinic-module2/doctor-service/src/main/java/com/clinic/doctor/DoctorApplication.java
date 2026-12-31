package com.clinic.doctor;

import com.clinic.doctor.model.Doctor;
import com.clinic.doctor.service.DoctorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;

@SpringBootApplication
public class DoctorApplication implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DoctorApplication.class);

    @Autowired
    private DoctorService doctorService;

    public static void main(String[] args) {
        SpringApplication.run(DoctorApplication.class, args);
    }

    @Override
    public void run(String... args) {
        // Seed initial doctors
        Doctor d1 = new Doctor("Петров Петро Петрович", "Терапевт", "+380671111111",
            List.of("09:00", "10:00", "11:00", "14:00", "15:00"));
        Doctor d2 = new Doctor("Сидорова Ганна Іванівна", "Кардіолог", "+380672222222",
            List.of("09:00", "10:00", "13:00", "14:00"));
        Doctor d3 = new Doctor("Коваленко Михайло Юрійович", "Хірург", "+380673333333",
            List.of("08:00", "09:00", "11:00", "15:00", "16:00"));

        doctorService.save(d1);
        doctorService.save(d2);
        doctorService.save(d3);

        log.info("Doctor service started. {} doctors loaded.", doctorService.getAllDoctors().size());
        doctorService.getAllDoctors().forEach(d ->
            log.info("  [{}] {} - {} | Slots: {}", d.getId(), d.getFullName(),
                d.getSpecialization(), d.getAvailableSlots()));
    }
}
