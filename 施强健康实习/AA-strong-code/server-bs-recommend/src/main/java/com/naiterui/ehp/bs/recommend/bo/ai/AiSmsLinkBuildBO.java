package com.naiterui.ehp.bs.recommend.bo.ai;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AiSmsLinkBuildBO
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/21 17:50
 */
@Data
public class AiSmsLinkBuildBO implements Serializable {
    private static final long serialVersionUID = 202510212025523523L;

    private Long ucPatientId;
    private Long ucDoctorId;
}
