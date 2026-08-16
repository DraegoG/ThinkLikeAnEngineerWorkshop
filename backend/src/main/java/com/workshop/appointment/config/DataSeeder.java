package com.workshop.appointment.config;

import com.workshop.appointment.domain.*;
import com.workshop.appointment.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class DataSeeder implements CommandLineRunner {
    private final DoctorRepository doctors;
    private final AppointmentSlotRepository slots;

    public DataSeeder(DoctorRepository doctors, AppointmentSlotRepository slots) { this.doctors = doctors; this.slots = slots; }

    @Override
    public void run(String... args) {
        if (doctors.count() > 0 || slots.count() > 0) {
            return;
        }
        Doctor cardiologist = doctors.save(new Doctor("Dr. Ananya Sharma", "Cardiologist"));
        Doctor dermatologist = doctors.save(new Doctor("Dr. Kabir Mehta", "Dermatologist"));
        Doctor pediatrician = doctors.save(new Doctor("Dr. Meera Singh", "Pediatrician"));
        LocalDate date = LocalDate.now();
        createSlots(cardiologist, date);
        createSlots(dermatologist, date);
        createSlots(pediatrician, date);
    }

    private void createSlots(Doctor doctor, LocalDate date) {
        for (int hour = 10; hour < 13; hour++) {
            var start = date.atTime(LocalTime.of(hour, 0));
            slots.save(new AppointmentSlot(doctor, start, start.plusMinutes(30)));
            var startHalf = date.atTime(LocalTime.of(hour, 30));
            slots.save(new AppointmentSlot(doctor, startHalf, startHalf.plusMinutes(30)));
        }
    }
}
