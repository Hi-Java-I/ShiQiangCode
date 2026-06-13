package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("工单请求实体类")
public class SimpleWorkOrderRequest implements Serializable {
    @ApiModelProperty("查询类型 ：1：医生/患者姓名 2：工单ID")
    private Integer searchType;
    @ApiModelProperty("医助 ID,精确搜索")
    private Long ucAssistantId;
    @ApiModelProperty("工单状态 ：空 ：全部 1：待分配 2 待处理 3 处理中 4 已完成 5 已失效")
    private Integer orderStatus;
    @ApiModelProperty("医生/患者姓名 工单ID")
    private String searchName;
    @ApiModelProperty("页码")
    private Integer pageNo = 1;
    @ApiModelProperty("页码大小")
    private Integer pageSize = 20;
}
