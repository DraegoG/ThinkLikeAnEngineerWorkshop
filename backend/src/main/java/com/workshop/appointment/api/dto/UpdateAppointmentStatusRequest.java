package com.workshop.appointment.api.dto;

import com.workshop.appointment.domain.AppointmentStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateAppointmentStatusRequest(@NotNull AppointmentStatus status) {}
