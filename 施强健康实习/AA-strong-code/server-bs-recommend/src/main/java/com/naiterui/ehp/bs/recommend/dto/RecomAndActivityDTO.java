package com.naiterui.ehp.bs.recommend.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @author liping
 * @since 2023/5/4
 */
@Data
@Accessors(chain = true)
public class RecomAndActivityDTO {

    @ApiModelProperty(value = "处方ID")
    private Long recommendId;

    @ApiModelProperty(value = "模板ID")
    private Long activityId;

    @ApiModelProperty(value = "模板名称")
    private String activityTemplateName;

    @ApiModelProperty(value = "临观活动分组名称")
    private String activityGroupName;

    @ApiModelProperty(value = "临观活动分组简介")
    private String activityGroupIntroduction;

    @ApiModelProperty(value = "模板生效开始时间")
    private Date beginTime;

    @ApiModelProperty(value = "模板生效结束时间")
    private Date endTime;

    @ApiModelProperty(value = "活动模板id")
    private Long activityTemplateId;

    @ApiModelProperty(value = "入组方式:0-综合入组,1-自动入组")
    private Integer groupingMode;

    @ApiModelProperty(value = "活动关联类型:0-推荐处方,1-推荐套餐")
    private Integer relationType;

    @ApiModelProperty(value = "活动关联的推荐处方/活动套餐ID")
    private Long relationId;

}
