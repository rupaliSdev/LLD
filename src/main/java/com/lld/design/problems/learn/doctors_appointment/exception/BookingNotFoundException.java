package com.lld.design.problems.learn.doctors_appointment.exception;

public class BookingNotFoundException extends RuntimeException {
    public BookingNotFoundException(String message) { super(message); }
}