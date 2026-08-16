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
                .map(s -> new SlotDto(s.getId(), s.getDoctor().getId(), s.getStartTime(), s.getEndTime(), s.isAvailable()))
                .toList();
    }

    public List<SlotDto> slotsForDoctor(Long doctorId, LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        return slots.findByDoctorIdAndStartTimeBetween(doctorId, start, end).stream()
                .map(s -> new SlotDto(s.getId(), s.getDoctor().getId(), s.getStartTime(), s.getEndTime(), s.isAvailable()))
                .toList();
    }

    @Transactional
    public AppointmentDto book(BookAppointmentRequest request) {
        Doctor doctor = doctors.findById(request.doctorId()).orElseThrow(() -> new EntityNotFoundException("Doctor not found"));
        AppointmentSlot slot = slots.findById(request.slotId()).orElseThrow(() -> new EntityNotFoundException("Slot not found"));
        if (!slot.isAvailable()) throw new SlotAlreadyBookedException(slot.getId());
        if (!slot.getDoctor().getId().equals(doctor.getId())) throw new IllegalArgumentException("Slot does not belong to selected doctor");

        Patient patient = new Patient(request.patientName(), request.patientEmail());
        Appointment appointment = appointments.findFirstByPatientEmailAndStatusOrderByCreatedAtDesc(request.patientEmail(), AppointmentStatus.SCHEDULED)
                .map(existing -> moveExistingAppointment(existing, patient, doctor, slot))
                .orElseGet(() -> createAppointment(patient, doctor, slot));
        return toDto(appointment);
    }

    public PatientSelectionDto currentSelection(String patientEmail) {
        return appointments.findFirstByPatientEmailAndStatusOrderByCreatedAtDesc(patientEmail, AppointmentStatus.SCHEDULED)
                .map(appointment -> new PatientSelectionDto(appointment.getId(), appointment.getDoctor().getId(), appointment.getSlot().getId()))
                .orElse(null);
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
                a.getDoctor().getId(), a.getDoctor().getName(), a.getSlot().getId(), a.getSlot().getStartTime(), a.getSlot().getEndTime(), a.getStatus());
    }

    private Appointment moveExistingAppointment(Appointment existing, Patient patient, Doctor doctor, AppointmentSlot nextSlot) {
        AppointmentSlot previousSlot = existing.getSlot();
        if (!previousSlot.getId().equals(nextSlot.getId())) {
            if (!nextSlot.isAvailable()) throw new SlotAlreadyBookedException(nextSlot.getId());
            previousSlot.markAvailable();
            nextSlot.markBooked();
        }
        existing.reschedule(patient, doctor, nextSlot);
        return appointments.save(existing);
    }

    private Appointment createAppointment(Patient patient, Doctor doctor, AppointmentSlot slot) {
        slot.markBooked();
        return appointments.save(new Appointment(patient, doctor, slot));
    }
}
