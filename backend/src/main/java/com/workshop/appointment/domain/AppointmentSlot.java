package com.workshop.appointment.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class AppointmentSlot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Doctor doctor;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private boolean available = true;

    protected AppointmentSlot() {}
    public AppointmentSlot(Doctor doctor, LocalDateTime startTime, LocalDateTime endTime) {
        this.doctor = doctor; this.startTime = startTime; this.endTime = endTime;
    }
    public Long getId() { return id; }
    public Doctor getDoctor() { return doctor; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public boolean isAvailable() { return available; }
    public void markBooked() { this.available = false; }
    public void markAvailable() { this.available = true; }
}
