package com.workshop.appointment.repo;

import com.workshop.appointment.domain.AppointmentSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentSlotRepository extends JpaRepository<AppointmentSlot, Long> {
    List<AppointmentSlot> findByDoctorIdAndStartTimeBetweenAndAvailableTrue(Long doctorId, LocalDateTime start, LocalDateTime end);
    List<AppointmentSlot> findByDoctorIdAndStartTimeBetween(Long doctorId, LocalDateTime start, LocalDateTime end);
}
