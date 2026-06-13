package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2025/6/24 11:37
 */
@Data
public class PatientRefundCancelFollowupMqMsg extends BaseMessage {
    /**
     * 组织ID
     */
    @ApiModelProperty("组织ID")
    private Long orgId;

    /**
     * 组织患者ID
     */
    @ApiModelProperty("组织患者ID")
    private String orgPatientId;

    @ApiModelProperty("业务id")
    private String businessId;

    @ApiModelProperty("业务类型 1-补充诊疗记录id 2-处方编号")
    private Integer businessType;

    /**
     * 医生id
     */
    @ApiModelProperty("医生ID")
    private Long doctorId;

}
