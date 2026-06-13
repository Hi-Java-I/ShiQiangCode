package com.naiterui.ehp.bs.cms.modules.activity.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ActivityDataDTO {

    @ApiModelProperty(value = "页码")
    private Integer pageNo;


    @ApiModelProperty(value = "页数")
    private Integer pageSize;

    @ApiModelProperty(value = "医院类型 1海南 2 桐庐")
    private Integer agencyId;

    @ApiModelProperty(value = "活动名称")
    private String activityName;

    @ApiModelProperty(value = "活动类型 0 线上 1线下")
    private Integer activityType;

    /*@ApiModelProperty(value = "活动时间")
    private List<Date> activityTime;*/

    @ApiModelProperty(value = "开始时间")
    private String beginTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;



}
