package com.naiterui.ehp.bs.patient.dto.doctor;

import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2025/5/13 09:54
 */
@Data
public class MenopauseDoctorDTO implements Serializable {

    private Integer userType;

    private Long ucUserId;

}
