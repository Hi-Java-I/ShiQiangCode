package com.drstrong.health.assistant.model.request.subTask;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CompleteSubTaskRequest {

    @ApiModelProperty(value = "任务ID")
    private Long taskId;

    @ApiModelProperty(value = "业务ID")
    private String businessId;

    @ApiModelProperty("业务类型")
    private String subTaskBusinessType;

    @ApiModelProperty("操作枚举 0 已知晓 1 修改复诊日期")
    private Integer operatorEnum;

    @ApiModelProperty("完成标识 1 自动完成 2 手动完成")
    private Integer finishFlag;

    @ApiModelProperty("扩展字段(根据各自业务自行处理)")
    private String extendedFields;

}