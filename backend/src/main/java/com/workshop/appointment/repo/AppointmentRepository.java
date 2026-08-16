package com.workshop.appointment.repo;

import com.workshop.appointment.domain.Appointment;
import com.workshop.appointment.domain.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDoctorIdOrderBySlotStartTimeAsc(Long doctorId);
    Optional<Appointment> findFirstByPatientEmailAndStatusOrderByCreatedAtDesc(String patientEmail, AppointmentStatus status);
}
