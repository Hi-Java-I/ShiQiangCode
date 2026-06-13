package com.drstrong.health.order.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

/**
 * @author: zkp
 * @date: 2022/1/14 18:15
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class MallHealthPrescriptionVO {
    private List<HealthPrescriptionInfoVO> healthPrescriptionInfoVOS;
}
