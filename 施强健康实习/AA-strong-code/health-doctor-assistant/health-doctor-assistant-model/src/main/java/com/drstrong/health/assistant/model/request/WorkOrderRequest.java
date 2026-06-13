package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@ApiModel("工单请求实体类")
public class WorkOrderRequest implements Serializable {
    @ApiModelProperty("请求类型 ： 1-工作台查询")
    private Integer requestType;
    @ApiModelProperty("工单id")
    private Long workOrderId;
    @ApiModelProperty("工单状态 ：空 ：全部 1：待分配 2 待处理 3 处理中 4 已完成 5 已失效 6 已转交")
    private Integer orderStatus;
    @ApiModelProperty("医助 ID,精确搜索")
    private Long ucAssistantId;
    @ApiModelProperty("医生 ID,精确搜索")
    private Long ucDoctorId;
    @ApiModelProperty("医生姓名,模糊搜索")
    private String ucDoctorName;
    @ApiModelProperty("患者姓名,模糊搜索")
    private String ucPatientName;

    @ApiModelProperty("患者+医生姓名,模糊搜索")
    private String searchName;
    @ApiModelProperty("创建时间")
    private List<Date> manageCreateTime;
    @ApiModelProperty("分配时间")
    private List<Date> manageAllotTime;
    @ApiModelProperty("处理时间")
    private List<Date> manageStartTime;
    @ApiModelProperty("结束时间")
    private List<Date> manageEndTime;
    @ApiModelProperty("事件类型")
    private String eventType;
    @ApiModelProperty("页码")
    private Integer pageNo = 1;
    @ApiModelProperty("页码大小")
    private Integer pageSize = 20;

}
