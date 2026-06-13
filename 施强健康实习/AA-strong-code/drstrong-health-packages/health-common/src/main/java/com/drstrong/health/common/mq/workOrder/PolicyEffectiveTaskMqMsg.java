package com.drstrong.health.common.mq.workOrder;

import com.drstrong.health.common.mq.BaseMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author xsh
 * 政策预约生效mq实体
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class PolicyEffectiveTaskMqMsg extends BaseMessage {

    @ApiModelProperty("政策生效任务表ID")
    private Long policyEffectiveTaskId;

    @ApiModelProperty("政策生效任务表IDS")
    private List<Long> policyEffectiveTaskIds;

}