package com.workshop.appointment.api;

import com.workshop.appointment.api.dto.*;
import com.workshop.appointment.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AppointmentController {
    private final AppointmentService service;
    public AppointmentController(AppointmentService service) { this.service = service; }

    @GetMapping("/doctors")
    public List<DoctorDto> doctors() { return service.listDoctors(); }

    @GetMapping("/doctors/{doctorId}/slots")
    public List<SlotDto> slots(@PathVariable Long doctorId,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.slotsForDoctor(doctorId, date);
    }

    @GetMapping("/patients/current-selection")
    public PatientSelectionDto currentSelection(@RequestParam String patientEmail) {
        return service.currentSelection(patientEmail);
    }

    @PostMapping("/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentDto book(@Valid @RequestBody BookAppointmentRequest request) { return service.book(request); }

    @GetMapping("/doctors/{doctorId}/appointments")
    public List<AppointmentDto> appointments(@PathVariable Long doctorId) { return service.appointmentsForDoctor(doctorId); }

    @PatchMapping("/appointments/{appointmentId}/status")
    public AppointmentDto updateStatus(@PathVariable Long appointmentId, @Valid @RequestBody UpdateAppointmentStatusRequest request) {
        return service.updateStatus(appointmentId, request.status());
    }
}
