package com.workshop.appointment.service;

public class SlotAlreadyBookedException extends RuntimeException {
    public SlotAlreadyBookedException(Long slotId) { super("Slot " + slotId + " is already booked"); }
}
