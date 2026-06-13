package com.drstrong.health.assistant.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @ClassName WorkOrderContentDTO
 * @Description
 * @Author xuchenkang
 * @Date 2024/7/16 16:44
 */
@Data
public class WorkOrderContentDTO implements Serializable {
    private static final long serialVersionUID = 202407161644523523L;
    @ApiModelProperty("操作时间")
    private Date operateTime;
    @ApiModelProperty("操作账号")
    private String operateAccount;
    @ApiModelProperty("操作行为")
    private Integer operateAction;
    @ApiModelProperty("需处理人名称(流转对象)")
    private String processorName;
    @ApiModelProperty("详情")
    private String detail;
}
