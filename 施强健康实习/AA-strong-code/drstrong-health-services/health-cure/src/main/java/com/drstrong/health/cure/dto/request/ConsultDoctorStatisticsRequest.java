package com.drstrong.health.cure.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "ConsultDoctorStatisticsRequest", description = "医生问诊统计查询参数")
public class ConsultDoctorStatisticsRequest {

    @ApiModelProperty(value = "当前页面", required = true)
    private Integer pageNo;

    @ApiModelProperty(value = "页面大小", required = true)
    private Integer pageSize;

//    @ApiModelProperty(value = "医生id", required = true)
//    private Long doctorId;

    @ApiModelProperty(value = "搜索姓名")
    private String searchName;

    @ApiModelProperty(value = "查询时间，格式yyyy-MM")
    private String searchDate;

    @ApiModelProperty(value = "医生用户中心id", hidden = true)
    private Long ucDoctorId;

    @ApiModelProperty(value = "查询开始时间", hidden = true)
    private String searchDateStart;

    @ApiModelProperty(value = "查询结束时间", hidden = true)
    private String searchDateEnd;

    @ApiModelProperty(value = "问诊状态，0全部、2已结束、34已取消")
    private Integer consultStatus;

}
