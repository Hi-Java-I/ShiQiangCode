package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 需求跟踪消息创建mq
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequireFollowSendMessageMqMsg  extends BaseMessage {

    /**
     * 自增主键
     */
    private Long id;

    /**
     * 患者UCID
     */
    private Long ucPatientId;

    /**
     * 实际发放命中创建场景：0：初始状态或健管提交 1：患者未绑定医生 2：补充诊疗记录无需复诊 3：患者已绑定医生未发起问诊 4：患者问诊后开具处方无复诊日期 5：患者补充诊疗记录无复诊日期 6：患者问诊后未开具处方
     */
    private Integer recordHitScene;

    @Override
    public String getSerialNumber() {
        return null;
    }
}
