package com.naiterui.ehp.bs.doctor.vo.activity;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ActivityTemplateVO {
    /**
    * 主键ID
    */
    @ApiModelProperty(value = "主键ID" ,required = true)
    private Long id;

    /**
    * 模板名称
    */
    @ApiModelProperty(value = "模板名称")
    private String activityTemplateName;

    /**
    * 模板类型 1: 线上 2：线下
    */
    @ApiModelProperty(value = "模板类型 1: 线上 2：线下")
    private Integer activityType;

    /**
    * 互联网医院：0：无  1：海南互联网医院 2：桐庐互联网医院
    */
    @ApiModelProperty(value = "互联网医院：0：无  1：海南互联网医院 2：桐庐互联网医院")
    private Integer agency;

    /**
    * 模板生效开始时间
    */
    @ApiModelProperty(value = "活动开始时间")
    private Date beginTime;

    /**
    * 模板生效结束时间
    */
    @ApiModelProperty(value = "活动结束时间")
    private Date endTime;

    /**
     * 关联列表
     */
    @ApiModelProperty(value = "推荐模板/药品列表 type区分")
    private List<ActivityReleationVO> list;

    @ApiModelProperty(value = "活动状态：0:未开始/1:进行中/2:已结束")
    private Integer activityStatus;

}