package com.naiterui.ehp.bs.cms.modules.activity.vo;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionRecom;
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
    @ApiModelProperty(value = "模板类型 0: 线上 1：线下 2：综合")
    private Integer activityType;

    /**
    * 互联网医院：0：无  1：海南互联网医院 2：桐庐互联网医院
    */
    @ApiModelProperty(value = "互联网医院：0：无  1：海南互联网医院 2：桐庐互联网医院")
    private Integer agencyId;

    /**
    * 模板生效开始时间
    */
    @ApiModelProperty(value = "活动开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date beginTime;

    /**
    * 模板生效结束时间
    */
    @ApiModelProperty(value = "活动结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date endTime;

    /**
     * 处方推荐模板列表
     */
    @ApiModelProperty(value = "处方推荐模板列表")
    private List<PrescriptionRecom> recomList;

    /**
     * 药品列表
     */
    @ApiModelProperty(value = "药品列表")
    private List<ActivityMedicationVO> medicationList;

    @ApiModelProperty(value = "关联列表")
    private List<ActivityReleationVO> releationList;

    @ApiModelProperty(value = "活动状态：0:未开始/1:进行中/2:已结束 3:已下架")
    private Integer activityStatus;

    @ApiModelProperty(value = "是否可编辑: 0-不可编辑  1-可编辑")
    private Integer editStatus;

    /**
     * 活动状态
     */
    @ApiModelProperty(value = "活动状态 模板启用状态 0：正常启用  1：停用")
    private Integer activityTemplateStatus;

    @ApiModelProperty("入组方式:0-综合入组,1-自动入组")
    private Integer groupingMode;

    @ApiModelProperty("诊断信息")
    private List<String> diagnosisList;

}