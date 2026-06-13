package com.naiterui.ehp.bs.recommend.dto.ai;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AiAgentTestCardDTO
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/20 11:34
 */
@Data
public class AiAgentTestCardDTO implements Serializable {
    private static final long serialVersionUID = 202510201134523523L;

    private Long ucPatientId;
    private Long ucDoctorId;
    private Integer cardType;
}
