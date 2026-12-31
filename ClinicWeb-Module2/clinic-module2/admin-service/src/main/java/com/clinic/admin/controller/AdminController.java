package com.clinic.admin.controller;

import com.clinic.admin.model.Appointment;
import com.clinic.admin.model.Patient;
import com.clinic.admin.repository.PatientRepository;
import com.clinic.admin.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/")
public class AdminController {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private AppointmentService appointmentService;

    @GetMapping
    public String home(Model model, @RequestParam(required = false) String keyword) {
        List<Patient> patients = (keyword != null && !keyword.isBlank())
            ? patientRepository.findByFullNameContainingIgnoreCase(keyword)
            : patientRepository.findAll();
        model.addAttribute("patients", patients);
        model.addAttribute("appointments", appointmentService.getAllAppointments());
        model.addAttribute("keyword", keyword);
        return "index";
    }

    @PostMapping("/patients")
    public String addPatient(@ModelAttribute Patient patient,
                             RedirectAttributes ra) {
        patientRepository.save(patient);
        ra.addFlashAttribute("message", "Пацієнта додано успішно");
        return "redirect:/";
    }

    @PostMapping("/patients/{id}/delete")
    public String deletePatient(@PathVariable Long id, RedirectAttributes ra) {
        patientRepository.deleteById(id);
        ra.addFlashAttribute("message", "Пацієнта видалено");
        return "redirect:/";
    }

    @PostMapping("/appointments")
    public String createAppointment(
            @RequestParam Long patientId,
            @RequestParam Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime time,
            RedirectAttributes ra) {
        try {
            Appointment a = appointmentService.createAppointment(patientId, doctorId, time);
            ra.addFlashAttribute("message",
                "Запис на прийом створено: " + a.getDoctorName() + " о " + a.getAppointmentTime());
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/appointments/{id}/cancel")
    public String cancelAppointment(@PathVariable Long id, RedirectAttributes ra) {
        try {
            appointmentService.cancelAppointment(id);
            ra.addFlashAttribute("message", "Запис скасовано");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }
}
