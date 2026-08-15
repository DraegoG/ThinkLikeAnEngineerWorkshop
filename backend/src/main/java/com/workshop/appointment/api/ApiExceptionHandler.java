package com.workshop.appointment.api;

import com.workshop.appointment.api.dto.ErrorResponse;
import com.workshop.appointment.service.SlotAlreadyBookedException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(SlotAlreadyBookedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    ErrorResponse slotAlreadyBooked(SlotAlreadyBookedException ex) {
        return new ErrorResponse("SLOT_ALREADY_BOOKED", "The selected appointment slot is no longer available.", Instant.now());
    }

    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    ErrorResponse notFound(EntityNotFoundException ex) {
        return new ErrorResponse("NOT_FOUND", ex.getMessage(), Instant.now());
    }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponse badRequest(Exception ex) {
        return new ErrorResponse("BAD_REQUEST", "Request is invalid. Check the submitted values.", Instant.now());
    }
}
