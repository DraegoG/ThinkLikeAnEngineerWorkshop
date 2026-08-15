package com.workshop.appointment.api.dto;

import com.workshop.appointment.domain.AppointmentStatus;
import java.time.LocalDateTime;

public record AppointmentDto(
        Long id,
        String patientName,
        String patientEmail,
        Long doctorId,
        String doctorName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        AppointmentStatus status
) {}
