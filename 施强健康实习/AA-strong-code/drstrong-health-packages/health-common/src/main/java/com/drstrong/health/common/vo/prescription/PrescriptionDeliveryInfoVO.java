package com.drstrong.health.common.vo.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description PrescriptionV1
 * @since 2024/7/25
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PrescriptionDeliveryInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("处方来源类型 1:平台 2:医生 3:合作")
    private Integer sourceType;

    @ApiModelProperty("协定方发货提示信息")
    private String deliveryPromptMessage;

    @Deprecated
    @ApiModelProperty("协定方本批单数信息")
    private Integer thisBatchOrderCountInfo;

    @Deprecated
    @ApiModelProperty("协定方起做数量")
    private Integer agreementStartMakingQuantity;
}
