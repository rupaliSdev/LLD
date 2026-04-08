package com.lld.design.problems.learn.doctors_appointment.strategy;

import org.nailyourinterview.lld.doctors_appointment.dto.DoctorSlot;

import java.util.List;

public interface SlotRankStrategy {
    List<DoctorSlot> rank(List<DoctorSlot> slots);
}
