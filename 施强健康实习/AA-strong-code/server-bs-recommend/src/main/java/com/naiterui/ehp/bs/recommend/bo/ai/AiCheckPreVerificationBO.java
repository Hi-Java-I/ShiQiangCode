package com.naiterui.ehp.bs.recommend.bo.ai;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AiCheckPreVerificationReq
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/17 9:48
 */
@Data
public class AiCheckPreVerificationBO implements Serializable {
    private static final long serialVersionUID = 202510170950523523L;

    private Long ucPatientId;
    private Long ucDoctorId;
}
