package com.naiterui.ehp.bs.doctor.dto;

import lombok.Data;

import java.util.List;

@Data
public class DoctorWeeklyRequest {
    private List<Long> doctorIds;
}
