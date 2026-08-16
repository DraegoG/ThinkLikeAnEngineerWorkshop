package com.workshop.appointment.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, cascade = CascadeType.PERSIST)
    private Patient patient;

    @ManyToOne(optional = false)
    private Doctor doctor;

    @OneToOne(optional = false)
    private AppointmentSlot slot;

    @Enumerated(EnumType.STRING)
    private AppointmentStatus status = AppointmentStatus.SCHEDULED;

    private LocalDateTime createdAt = LocalDateTime.now();

    protected Appointment() {}
    public Appointment(Patient patient, Doctor doctor, AppointmentSlot slot) {
        this.patient = patient; this.doctor = doctor; this.slot = slot;
    }
    public Long getId() { return id; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public AppointmentSlot getSlot() { return slot; }
    public AppointmentStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void updateStatus(AppointmentStatus status) { this.status = status; }
    public void reschedule(Patient patient, Doctor doctor, AppointmentSlot slot) {
        this.patient = patient;
        this.doctor = doctor;
        this.slot = slot;
        this.status = AppointmentStatus.SCHEDULED;
    }
}
