package com.workshop.appointment.service;

import com.workshop.appointment.api.dto.*;
import com.workshop.appointment.domain.*;
import com.workshop.appointment.repo.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {
    private final DoctorRepository doctors;
    private final AppointmentSlotRepository slots;
    private final AppointmentRepository appointments;

    public AppointmentService(DoctorRepository doctors, AppointmentSlotRepository slots, AppointmentRepository appointments) {
        this.doctors = doctors; this.slots = slots; this.appointments = appointments;
    }

    public List<DoctorDto> listDoctors() {
        return doctors.findAll().stream().map(d -> new DoctorDto(d.getId(), d.getName(), d.getSpecialization())).toList();
    }

    public List<SlotDto> availableSlots(Long doctorId, LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        return slots.findByDoctorIdAndStartTimeBetweenAndAvailableTrue(doctorId, start, end).stream()
                .map(s -> new SlotDto(s.getId(), s.getDoctor().getId(), s.getStartTime(), s.getEndTime()))
                .toList();
    }

    @Transactional
    public AppointmentDto book(BookAppointmentRequest request) {
        Doctor doctor = doctors.findById(request.doctorId()).orElseThrow(() -> new EntityNotFoundException("Doctor not found"));
        AppointmentSlot slot = slots.findById(request.slotId()).orElseThrow(() -> new EntityNotFoundException("Slot not found"));
        if (!slot.isAvailable()) throw new SlotAlreadyBookedException(slot.getId());
        if (!slot.getDoctor().getId().equals(doctor.getId())) throw new IllegalArgumentException("Slot does not belong to selected doctor");

        Patient patient = new Patient(request.patientName(), request.patientEmail());
        slot.markBooked();
        Appointment appointment = appointments.save(new Appointment(patient, doctor, slot));
        return toDto(appointment);
    }

    public List<AppointmentDto> appointmentsForDoctor(Long doctorId) {
        return appointments.findByDoctorIdOrderBySlotStartTimeAsc(doctorId).stream().map(this::toDto).toList();
    }

    @Transactional
    public AppointmentDto updateStatus(Long appointmentId, AppointmentStatus status) {
        Appointment appointment = appointments.findById(appointmentId).orElseThrow(() -> new EntityNotFoundException("Appointment not found"));
        appointment.updateStatus(status);
        return toDto(appointment);
    }

    private AppointmentDto toDto(Appointment a) {
        return new AppointmentDto(a.getId(), a.getPatient().getName(), a.getPatient().getEmail(),
                a.getDoctor().getId(), a.getDoctor().getName(), a.getSlot().getStartTime(), a.getSlot().getEndTime(), a.getStatus());
    }
}
