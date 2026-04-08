package com.lld.design.problems.learn.doctors_appointment.exception;

public class DoctorNotFoundException extends RuntimeException {
    public DoctorNotFoundException(String message) { super(message); }
}