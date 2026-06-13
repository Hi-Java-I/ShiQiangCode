package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.workOrder.base.CommonWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liping
 * @since 2022/12/6
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundToConfirmMqMsg extends CommonWorkOrderMqMsg {

    @ApiModelProperty("处方编号")
    private String recomSerialNumber;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("售后编号")
    private String postsaleSn;

    @ApiModelProperty("随访计划id")
    private Long follUpPlanId;

    @Override
    public String getSerialNumber() {
        return this.recomSerialNumber;
    }

}
