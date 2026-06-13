package com.naiterui.ehp.bs.cms.modules.activity.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ActivityCyclePlanItemDTO {

    @ApiModelProperty(value = "类型1：药品签收  2：用药结束  3：上传线下病历  4：购买完成时间（当选择这个时后面的几个时间参数都可以不填）")
    private Integer referenceType;

    @ApiModelProperty(value = "基准时间之后延迟执行数量")
    private Integer delayNumber;

    @ApiModelProperty(value = "基准时间之后延迟执行单位：0-天  1-周")
    private Integer delayUnit;

    @ApiModelProperty(value = "触发类型：1-量表 2-检查单")
    private Integer actionType;

    @ApiModelProperty(value = "计划项顺序")
    private Integer itemOrder;

    @ApiModelProperty(value = "执行触发具体时间")
    @NotNull(message = "执行触发具体时间不能为空")
    private String actionTime;

    @ApiModelProperty(value = "量表时不能为空  传量表id和name")
    private List<ActionBusinessInfoDTO> actionBusinessInfoList;
    //private List<ActionBusinessInfoDTO> actionBusinessInfoList;

}