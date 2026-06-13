package com.drstrong.health.cure.constants;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/4/14
 */
public interface HealthLogConstant {

    /**
     * 线下挂号操作日志
     */
    String REGISTRATION_OPERATION = "registration";

    /**
     * 预约挂号操作日志
     */
    String APPOINTMENT_REGISTER_OPERATION = "appointmentRegister";

    String RESERVE_ORDER_CREATE_OPERATION = "创建复诊预约单：%s | %s";

    String RESERVE_ORDER_UPDATE_OPERATION = "修改复诊预约单，变更为：%s | %s";

    String RESERVE_CONFIRM_DATE_OPERATION = "%s：%s | %s";

    String REMARK_TITLE = "复诊日为-%s";
    String SYSTEM_DEFAULT_REMARK = "系统默认14天";
    String ARTIFICIAL_SET_REMARK = "人为设置";
    String ACCORD_MEDICATION_REMARK = "系统根据用药计算复诊日";
    String AI_ASSISTANT_REMARK = "智能医助兜底确认";
    String SYNC_CURE_DATE = "已同步挂号信息";
}
