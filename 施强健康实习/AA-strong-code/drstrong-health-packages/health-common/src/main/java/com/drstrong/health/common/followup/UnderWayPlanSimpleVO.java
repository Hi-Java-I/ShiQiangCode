package com.drstrong.health.common.followup;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;

@Data
@Accessors(chain = true)
public class UnderWayPlanSimpleVO {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "是否存在标识",required = true)
    private boolean existFlag = false;

//    @ApiModelProperty(value = "临观标识：0-医生随访  1-临观随访",required = true)
//    private Integer activityFlag;

    @ApiModelProperty(value = "随访类型标识：0-医生随访  1-临观随访 2-平台随访",required = true)
    private Integer followupType;

    @ApiModelProperty(value = "随访ID或者临观随访计划ID",required = true)
    private Long followupPlanId;

    @ApiModelProperty(value = "随访状态 0：未开始 1：进行中 2：已结束  3: 已取消", required = true)
    private Integer followupStatus;

    @ApiModelProperty(value = "随访计划名称：医生随访取的是随访模板的名称、临观随访取活动名称",required = true)
    @NotEmpty(message = "随访计划名称不能为空")
    private String fuPlanName;

}
