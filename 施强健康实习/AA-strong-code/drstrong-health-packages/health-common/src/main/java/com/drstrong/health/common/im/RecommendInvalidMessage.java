package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 处方作废 22004
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendInvalidMessage implements ImMessage {

    @ApiModelProperty("处方类型 参照 PrescriptionTypeEnum")
    private Integer prescriptionType;

    /**
     * 处方id
     */
    private Long recomId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 处方订单号
     */
    private String serialNumber;

    /**
     * 价格
     */
    private String price;

    /**
     * 备注信息
     */
    private String remark;

    /**
     * 提示信息
     */
    private String content;
}
