package com.clinic.doctor;

import com.clinic.doctor.controller.DoctorRestController;
import com.clinic.doctor.model.Doctor;
import com.clinic.doctor.service.DoctorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DoctorRestController.class)
class DoctorRestControllerTest {

    @Autowired MockMvc mockMvc;
    @MockBean DoctorService doctorService;

    @Test
    void getAll_returnsListJson() throws Exception {
        Doctor d = new Doctor("Петров П.П.", "Терапевт", "+380671111111", List.of("09:00"));
        d.setId(1L);
        when(doctorService.getAllDoctors()).thenReturn(List.of(d));

        mockMvc.perform(get("/api/doctors"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].fullName").value("Петров П.П."));
    }

    @Test
    void checkAvailability_available_returnsTrue() throws Exception {
        Doctor d = new Doctor("Петров П.П.", "Терапевт", "+380671111111", List.of("10:00"));
        d.setId(1L);
        when(doctorService.findById(1L)).thenReturn(Optional.of(d));
        when(doctorService.isAvailable(1L, LocalDateTime.of(2026, 6, 10, 10, 0))).thenReturn(true);

        mockMvc.perform(get("/api/doctors/1/availability")
                .param("time", "2026-06-10T10:00:00"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.available").value(true))
            .andExpect(jsonPath("$.doctorName").value("Петров П.П."));
    }

    @Test
    void checkAvailability_doctorNotFound_returns404() throws Exception {
        when(doctorService.findById(99L)).thenReturn(Optional.empty());
        mockMvc.perform(get("/api/doctors/99/availability")
                .param("time", "2026-06-10T10:00:00"))
            .andExpect(status().isNotFound());
    }
}
