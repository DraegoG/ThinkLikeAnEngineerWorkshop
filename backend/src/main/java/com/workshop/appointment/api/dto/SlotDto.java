package com.workshop.appointment.api.dto;

import java.time.LocalDateTime;

public record SlotDto(Long id, Long doctorId, LocalDateTime startTime, LocalDateTime endTime, boolean available) {}
