package com.clinic.doctor.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "doctors")
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private String specialization;
    private String phone;

    @ElementCollection
    @CollectionTable(name = "doctor_slots", joinColumns = @JoinColumn(name = "doctor_id"))
    @Column(name = "available_slot")
    private List<String> availableSlots; // e.g. "09:00", "10:00"

    public Doctor() {}

    public Doctor(String fullName, String specialization, String phone, List<String> slots) {
        this.fullName = fullName;
        this.specialization = specialization;
        this.phone = phone;
        this.availableSlots = slots;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String s) { this.specialization = s; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public List<String> getAvailableSlots() { return availableSlots; }
    public void setAvailableSlots(List<String> slots) { this.availableSlots = slots; }
}
