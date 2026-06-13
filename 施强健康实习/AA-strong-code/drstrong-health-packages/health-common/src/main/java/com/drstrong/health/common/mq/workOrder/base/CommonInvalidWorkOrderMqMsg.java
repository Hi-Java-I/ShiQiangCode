package com.drstrong.health.common.mq.workOrder.base;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工单事件MQ传输公共基类（失效）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CommonInvalidWorkOrderMqMsg extends CommonWorkOrderMqMsg{

    /**
     * 私聊/三方会话 失效工单
     */
    public static final Integer INVALID_TYPE_IM = 1;

    /**
     * 虚拟电话 失效工单
     */
    public static final Integer INVALID_TYPE_TCCC =2;

    /**
     * 疗效判断工单 BD
     * 用药计划变为无效
     */
    public static final Integer EFFECTIVENESS_BD_INVALID_TYPE_$_PATIENT_MEDICATION_SCHEDULE_INVALID =1901;

    /**
     * 工单BusinessType+失效类型
     * @see cn.strong.letao.work.order.constants.WorkOrderBusinessType
     * 失效类型 继承子类要做好常量的维护
     */
    private Integer invalidType;
}
