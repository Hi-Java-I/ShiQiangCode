package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@ApiModel("工单日志")
public class WorkOrderLogVO implements Serializable {

    @ApiModelProperty("操作时间")
    private Date operationTime;

    @ApiModelProperty("操作人")
    private String operateAccount;

    @ApiModelProperty("操作行为")
    private Integer operateAction;

    @ApiModelProperty("操作行为描述")
    private String operateActionDesc;

    @ApiModelProperty("流转对象")
    private String processorName;

    @ApiModelProperty("详情")
    private String detail;

    @ApiModelProperty("流程ID")
     private Long processId;

    @ApiModelProperty("流程标题")
    private String processTitle;

    @ApiModelProperty("详情-拼接埋点")
    private String newDetail;
}
