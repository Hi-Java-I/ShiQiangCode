package com.naiterui.ehp.bs.emr.vo.healtharchives.dto;

import lombok.Builder;
import lombok.Data;

/**
 * @Author zkp
 * @Date 2022/6/20 21:45
 **/
@Data
@Builder
public class BusinessIdDTO {
    private Long patientId;

    private Long doctorId;
}
