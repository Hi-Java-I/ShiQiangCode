package com.drstrong.health.assistant.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("工单信息入参")
public class WorkOrderInfoBO implements Serializable {

    @ApiModelProperty("事件类型")
    private String eventName;

    @ApiModelProperty("租户ID")
    private Integer tenantId;

    @ApiModelProperty("工单业务类型：1-私聊工单；2-建档工单；3-随访确认工单；4-疗效追踪工单")
    private Integer workOrderBusinessType;

    @ApiModelProperty("扩展信息,json格式")
    private String extraInfo;

    @ApiModelProperty("时间请求ID")
    private Long requestId;

    @ApiModelProperty("父工单ID")
    private Long parentId;

    @ApiModelProperty("工单等级：10-低；20-中；30-高")
    private Integer priority;

    @ApiModelProperty("工单备注")
    private String remark;

    @ApiModelProperty("工单来源：1-系统；2-个人")
    private Integer source;

    @ApiModelProperty("工单标题")
    private String title;
}
