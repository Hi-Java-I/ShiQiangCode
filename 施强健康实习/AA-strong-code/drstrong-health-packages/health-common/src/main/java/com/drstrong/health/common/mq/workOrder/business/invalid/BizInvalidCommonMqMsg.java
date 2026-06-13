package com.drstrong.health.common.mq.workOrder.business.invalid;

import com.drstrong.health.common.mq.BaseMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Set;

/**
 * 工单失效事件：不同于自动完成
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BizInvalidCommonMqMsg extends BaseMessage {

    @ApiModelProperty("工单ID  优先级最高")
    private Set<Long> workOrderIds;

    @ApiModelProperty("工单业务类型 cn.strong.letao.work.order.constants.WorkOrderBusinessType")
    private Set<Integer> workOrderBusinessTypes;

    @ApiModelProperty("工单业务类型 优先级高于 workOrderBusinessTypes")
    private Integer workOrderBusinessType;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("工单失效原因")
    private String workOrderInvalidReason;

    @ApiModelProperty("处方ID 处方作废工单时需要传")
    private Long recomId;

    @ApiModelProperty("问诊单ID")
    private Long cureConsultId;

}
