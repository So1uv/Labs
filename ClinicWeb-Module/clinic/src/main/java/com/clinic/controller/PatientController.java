package com.clinic.controller;

import com.clinic.model.Patient;
import com.clinic.repository.PatientRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class PatientController {

    private final PatientRepository patientRepository;

    public PatientController(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @GetMapping("/")
    public String viewHomePage(Model model, @RequestParam(required = false) String keyword) {
        List<Patient> patients;

        System.out.println("DEBUG: Пошуковий запит отримано -> " + keyword);

        if (keyword != null && !keyword.isEmpty()) {
            patients = patientRepository.findByFullNameContainingIgnoreCase(keyword);
            System.out.println("DEBUG: Знайдено пацієнтів у базі: " + patients.size());
        } else {
            patients = patientRepository.findAll();
        }

        model.addAttribute("patients", patients);
        model.addAttribute("newPatient", new Patient());
        model.addAttribute("keyword", keyword);

        return "index";
    }

    @PostMapping("/save")
    public String savePatient(@ModelAttribute("newPatient") Patient patient) {
        patientRepository.save(patient);
        return "redirect:/";
    }

    @GetMapping("/delete/{id}")
    public String deletePatient(@PathVariable(value = "id") long id) {
        patientRepository.deleteById(id);
        return "redirect:/";
    }
}