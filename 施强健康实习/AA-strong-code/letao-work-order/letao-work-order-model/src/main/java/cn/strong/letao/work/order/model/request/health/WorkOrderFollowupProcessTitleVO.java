package cn.strong.letao.work.order.model.request.health;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("复诊提醒工单失效代办返回")
public class WorkOrderFollowupProcessTitleVO implements Serializable {
    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty("失效状态内容")
    private String processTitle;

}