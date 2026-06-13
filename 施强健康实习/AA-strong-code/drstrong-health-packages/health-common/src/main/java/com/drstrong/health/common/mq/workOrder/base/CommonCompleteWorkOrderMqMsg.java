package com.drstrong.health.common.mq.workOrder.base;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工单事件MQ传输公共基类（完成）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CommonCompleteWorkOrderMqMsg extends CommonWorkOrderMqMsg{

    /**
     * 私聊/三方会话 完成工单
     */
    public static final Integer COMPLETE_$_TYPE_IM = 1;

    /**
     * 虚拟电话 完成工单
     */
    public static final Integer COMPLETE_TYPE_$_TCCC =2;

    /**
     * 复诊提醒 BD 完成类型
     * 患者与同个医生的   问诊（发起申请即算〉
     */
    public static final int REMINDER_BC_COMPLETE_TYPE_$_CREATE_CURE = 601;

    /**
     * 复诊提醒 BD 完成类型
     * 患者与同个医生的   续方申请（发起申请即算〉
     */
    public static final int REMINDER_BC_COMPLETE_TYPE_$_CREATE_REQUIRE_MEDICATION = 602;

    /**
     * 复诊提醒 BD 完成类型
     * 患者与同个医生的   预约单（发起申请即算〉
     */
    public static final int REMINDER_BC_COMPLETE_TYPE_$_CREATE_ORDER_REGISTER = 603;

    /**
     * 疗效判断工单 BD  完成类型
     * 处方已经判断
     */
    public static final int EFFECTIVENESS_BD_COMPLETE_TYPE_$_RECOMMEND_HAD_JUDGED = 1901;

    @ApiModelProperty("续方工单-医生重新开具处方-完成DA工单")
    public static final int RENEWAL_APPLICATION_DA_COMPLETE_TYPE_$_NEW_RECOMMEND = 1403;

    @ApiModelProperty("续方工单-医生重新开具处方-完成BD工单")
    public static final int RENEWAL_APPLICATION_BD_COMPLETE_TYPE_$_NEW_RECOMMEND = 1404;

    @ApiModelProperty("私聊工单-所有消息已撤回")
    public static final int HUIHUI_PRIVATE_CHAT_DA_COMPLETE_TYPE_$_IM_REVOCATION = 102;

    /**
     * 工单BusinessType+失效类型
     * @see cn.strong.letao.work.order.constants.WorkOrderBusinessType
     * 完成类型 继承子类要做好常量的维护
     */
    private Integer completeType;
}
