package com.drstrong.health.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UniteStatusVO {

    public static final Integer WAIT_AUDIT = 13050432;
    public static final Integer HAS_BEEN_CLAIMED = 13050431;
    public static final Integer SUCCESS = 0;

    private Integer code;

    private String msg;

    /**
     * 缺省图
     */
    private String defaultImageUrl;

    /**
     * 联合处方内部类型，1 治疗方案，2 用药建议
     */
    private Integer unionPrescriptionInnerType;

    private Long ucPatientId;
}
