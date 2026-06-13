package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author zws
 * 随访生成延时发送消息
 * 以随访阶段为维度
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class FuFollowupSendMqMsg extends BaseMessage {

    @ApiModelProperty("随访计划执行子表id")
    private Long followupPlanExecutionId;

    /**
     * 做版本兼容，由于MQ消费获取不到对应的版本号
     */
    @ApiModelProperty("版本号")
    private String version;
}