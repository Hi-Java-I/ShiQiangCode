package com.naiterui.ehp.bs.cms.modules.activity.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@ApiModel(value = "ActivityTemplateRequest", description = "活动列表-活动列表分页查询请求参数")
public class ActivityTemplateRequest {

    @ApiModelProperty(value = "当前页码", required = true)
    private Integer pageNo;

    @ApiModelProperty(value = "每页条数", required = true)
    private Integer pageSize;

    @ApiModelProperty(value = "模板名称")
    private String activityTemplateName;

    @ApiModelProperty(value = "模板类型 1: 线上 2：线下")
    private Integer activityType;

    @ApiModelProperty(value = "互联网医院：0：无  1：海南互联网医院 2：桐庐互联网医院")
    private Integer agencyId;

    @ApiModelProperty(value = "模板生效开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date beginTime;

    @ApiModelProperty(value = "模板生效结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @ApiModelProperty(value = "活动状态")
    private Integer activityTemplateStatus;
}
