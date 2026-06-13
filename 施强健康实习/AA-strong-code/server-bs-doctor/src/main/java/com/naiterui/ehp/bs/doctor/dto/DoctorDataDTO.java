package com.naiterui.ehp.bs.doctor.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/16
 */
@Data
public class DoctorDataDTO {

    private Long doctorId;

    private Long teamId;

    private BigDecimal num;

    private String date;

    public DoctorDataDTO(Long doctorId, Long teamId, BigDecimal num, String date) {
        this.doctorId = doctorId;
        this.teamId = teamId;
        this.num = num;
        this.date = date;
    }
}
