package com.naiterui.ehp.bs.cms.modules.activity.vo;


import com.drstrong.health.common.dto.prescription.CommonDiagnosisDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityCyclePlanDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import java.util.Date;
import java.util.List;


@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ActivityTemplateNewVO {

    @ApiModelProperty(value = "活动模板主键ID", required = true)
    private Long activityTemplateId;

    @ApiModelProperty(value = "模板名称")
    private String activityTemplateName;

    @ApiModelProperty(value = "模板类型 0: 线上 1：线下 2：综合  当前版本固定传2")
    private Integer activityType = 2;

    @ApiModelProperty(value = "互联网医院：0：无  1：海南互联网医院 2：桐庐互联网医院")
    private Integer agencyId;

    @ApiModelProperty(value = "临观平台组名称")
    private String activityGroupName;

    @ApiModelProperty(value = "平台组简介")
    private String activityGroupIntroduction;

    @ApiModelProperty(value = "模板生效开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date beginTime;

    @ApiModelProperty(value = "模板生效结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @ApiModelProperty(value = "临观随访计划名")
    private String activityPlanName;

    @ApiModelProperty(value = "模板启用状态 0：正常启用  1：停用")
    private Integer templateStatus;

    @ApiModelProperty(value = "入组方式:0-综合入组,1-自动入组")
    private Integer groupingMode;

    @ApiModelProperty("诊断列表")
    private List<CommonDiagnosisDTO> diagnosisList;

    @ApiModelProperty("关联的推荐处方/活动套餐信息")
    private List<ActivityReleationVO> activityRelationList;

    @ApiModelProperty(value = "随访周期计划列表")
    private List<ActivityCyclePlanDTO> activityCyclePlanList;

}