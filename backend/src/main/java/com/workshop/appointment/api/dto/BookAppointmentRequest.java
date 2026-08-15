package com.workshop.appointment.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BookAppointmentRequest(
        @NotBlank String patientName,
        @Email @NotBlank String patientEmail,
        @NotNull Long doctorId,
        @NotNull Long slotId
) {}
