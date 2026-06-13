package com.drstrong.health.common.mq.workOrder.business;


import com.drstrong.health.common.mq.workOrder.base.CommonInvalidWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;


/**
 * 有效判断工单（创建）
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EffectivenessInvalidMqMsg extends CommonInvalidWorkOrderMqMsg {
    @ApiModelProperty("用药周期id")
    private String patientMedicationScheduleId;
    @ApiModelProperty("处方编号")
    private String recommendSerialNumber;
    @ApiModelProperty("处方id")
    private Long prescriptionId;

}
