package com.drstrong.health.common.mq;

import com.drstrong.health.common.enums.ActivityCyclePlanItemTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author zws
 * 临观活动随访计划触发
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ActivityCyclePlanTaskMqMsg extends BaseMessage {

    @ApiModelProperty("触发类型")
    private ActivityCyclePlanItemTypeEnum activityCyclePlanItemTypeEnum;

    @ApiModelProperty("业务id")
    private String businessId;

    @ApiModelProperty("当是随访计划执行mq时：历史数据为null  businessId表示activityTemplateId 新版只要有值 businessId表示 follow_up_plan_flow_id")
    private Integer businessType;
}