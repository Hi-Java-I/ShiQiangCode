package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.workOrder.base.CommonWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liping
 * @since 2022/11/25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecomStatusJudgeMqMsg extends CommonWorkOrderMqMsg {

    @ApiModelProperty("处方id")
    private Long recomId;

    @ApiModelProperty("处方笺编号")
    private String recomSerialNumber;

    @ApiModelProperty("中台：处方状态")
    private Integer prescriptionStatus;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @Override
    public String getSerialNumber() {
        return this.recomId.toString();
    }

}