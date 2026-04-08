package com.lld.design.problems.learn.doctors_appointment.exception;

public class PatientNotFoundException extends RuntimeException {
    public PatientNotFoundException(String message) { super(message); }
}