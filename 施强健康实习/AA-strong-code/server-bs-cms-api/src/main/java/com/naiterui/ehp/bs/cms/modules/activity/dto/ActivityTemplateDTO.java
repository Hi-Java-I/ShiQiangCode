package com.naiterui.ehp.bs.cms.modules.activity.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityReleationVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.Max;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.Date;
import java.util.List;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ActivityTemplateDTO {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID", required = true)
    private Long id;

    /**
     * 模板名称
     */
    @ApiModelProperty(value = "模板名称")
    @NotNull(message = "活动名称不能为空")
    @Pattern(regexp = "^[\\u4E00-\\u9FA5A-Za-z0-9]+$", message = "模板名称不能包含特殊字符")
    private String activityTemplateName;

    /**
     * 模板类型 1: 线上 2：线下
     */
    @ApiModelProperty(value = "模板类型 1: 线上 2：线下")
    @NotNull(message = "活动类型不能为空")
    private Integer activityType;

    /**
     * 互联网医院：0：无  1：海南互联网医院 2：桐庐互联网医院
     */
    @ApiModelProperty(value = "互联网医院：0：无  1：海南互联网医院 2：桐庐互联网医院")
    private Integer agencyId;

    /**
     * 模板生效开始时间
     */
    @ApiModelProperty(value = "模板生效开始时间")
    @NotNull(message = "活动开始时间不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date beginTime;

    /**
     * 模板生效结束时间
     */
    @ApiModelProperty(value = "模板生效结束时间")
    @NotNull(message = "活动结束时间不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /**
     * 处方推荐模板列表
     */
    @ApiModelProperty(value = "处方关联模板/药品")
    private List<ActivityReleationVO> activityReleation;

    /**
     * 活动状态
     */
    @ApiModelProperty(value = "活动状态")
    private Integer activityTemplateStatus;
}