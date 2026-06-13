package com.naiterui.ehp.bs.cms.modules.activity.dto;


import com.drstrong.health.common.dto.prescription.CommonDiagnosisDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplate;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityReleationVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ActivityTemplateNewDTO {

    @ApiModelProperty(value = "活动模板主键ID", required = true)
    private Long activityTemplateId;

    @ApiModelProperty(value = "模板名称")
    @NotNull(message = "活动名称不能为空")
    @Length(max = 60, message = "模板名称长度不能超过60")
    @Pattern(regexp = "^[\\u4E00-\\u9FA5A-Za-z0-9]+$", message = "模板名称不能包含特殊字符")
    private String activityTemplateName;

    @ApiModelProperty(value = "模板类型 0: 线上 1：线下 2：综合  当前版本固定传2")
    private Integer activityType = 2;

    @ApiModelProperty(value = "互联网医院：0：无  1：海南互联网医院 2：桐庐互联网医院")
    @NotNull(message = "互联网医院不能为空")
    private Integer agencyId;

    @ApiModelProperty(value = "模板生效开始时间")
    @NotNull(message = "活动开始时间不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date beginTime;

    @ApiModelProperty(value = "模板生效结束时间")
    @NotNull(message = "活动结束时间不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @ApiModelProperty(value = "推荐处方关联模板")
    @NotEmpty(message = "推荐处方关联模板不能为空")
    private List<ActivityReleationVO> activityRelationList;

    @ApiModelProperty(value = "临观平台组名称")
    @NotEmpty(message = "临观平台组名称不能为空")
    private String activityGroupName;

    @ApiModelProperty(value = "平台组简介")
    @NotNull(message = "平台组简介不能为空")
    private String activityGroupIntroduction;

    @ApiModelProperty(value = "随访计划名称")
    // @NotNull(message = "随访计划名称不能为空")
    private String activityPlanName;

    @ApiModelProperty(value = "随访周期计划列表")
    private List<ActivityCyclePlanDTO> activityCyclePlanList;

    /**
     * 用于参数中间传递
     */
    @JsonIgnore
    private ActivityTemplate activityTemplate;

    @ApiModelProperty("诊断列表")
    @NotEmpty(message = "诊断列表不能为空")
    @Size(max = 20,message = "关联的诊断最多20个")
    private List<CommonDiagnosisDTO> diagnosisList;

    @ApiModelProperty(value = "入组方式:0-综合入组,1-自动入组")
    private Integer groupingMode;
}