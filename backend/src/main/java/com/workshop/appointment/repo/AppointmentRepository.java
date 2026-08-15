package com.workshop.appointment.repo;

import com.workshop.appointment.domain.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDoctorIdOrderBySlotStartTimeAsc(Long doctorId);
}
