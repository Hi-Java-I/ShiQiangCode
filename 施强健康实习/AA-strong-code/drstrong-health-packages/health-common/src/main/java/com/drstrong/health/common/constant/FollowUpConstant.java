package com.drstrong.health.common.constant;

public class FollowUpConstant {

    /**
     * 计划状态 0：未开始 1：进行中 2：已结束  3: 已取消
     */
    public static final int PLAN_STATUS_INIT = 0;

    /**
     * 计划状态 0：未开始 1：进行中 2：已结束  3: 已取消
     */
    public static final int PLAN_STATUS_ING = 1;

    /**
     * 计划状态 0：未开始 1：进行中 2：已结束  3: 已取消
     */
    public static final int PLAN_STATUS_END = 2;

    /**
     * 计划状态 0：未开始 1：进行中 2：已结束  3: 已取消
     */
    public static final int PLAN_STATUS_CANCEL = 3;

    /**
     * 流程类型：1: 药品签收  2 中期回访 3 复诊提醒 4 用药结束回访  5 临观推送
     */
    public static final int FLOW_TYPE_INIT = 1;

    /**
     * 流程类型：1: 药品签收  2 中期回访 3 复诊提醒 4 用药结束回访  5 临观推送
     */
    public static final int FLOW_TYPE_MID = 2;

    /**
     * 流程类型：1: 药品签收  2 中期回访 3 复诊提醒 4 用药结束回访  5 临观推送
     */
    public static final int FLOW_TYPE_RECONSULT = 3;

    /**
     * 流程类型：1: 药品签收  2 中期回访 3 复诊提醒 4 用药结束回访  5 临观推送
     */
    public static final int FLOW_TYPE_END = 4;

    /**
     * 流程类型：1: 药品签收  2 中期回访 3 复诊提醒 4 用药结束回访  5 临观推送
     */
    public static final int FLOW_TYPE_ACTIVITY = 5;

    /**
     * 流程类型：1: 药品签收  2 中期回访 3 复诊提醒 4 用药结束回访  5 临观推送
     */
    public static final String FLOW_NAME_INIT = "药品签收";

    /**
     * 流程类型：1: 药品签收  2 中期回访 3 复诊提醒 4 用药结束回访  5 临观推送
     */
    public static final String FLOW_NAME_MID = "第%d次中期回访";

    /**
     * 疗效跟踪
     */
    public static final String EFFECT = "第%d次疗效跟踪";

    /**
     * 流程类型：1: 药品签收  2 中期回访 3 复诊提醒 4 用药结束回访  5 临观推送
     */
    public static final String FLOW_NAME_RECONSULT = "复诊提醒";

    /**
     * 流程类型：1: 药品签收  2 中期回访 3 复诊提醒 4 用药结束回访  5 临观推送
     */
    public static final String FLOW_NAME_END = "用药结束";

    /**
     * 流程类型：1: 药品签收  2 中期回访 3 复诊提醒 4 用药结束回访  5 临观推送
     */
    public static final String FLOW_NAME_ACTIVITY = "临观推送";

    public static final String EFFICACY_TRACKING = "efficacyTracking";

    /**
     * 随访推送类型：0:系统，1:健管
     */
    public static final int FLOW_PUSH_TYPE_SYSTEM = 0;
    public static final int FLOW_PUSH_TYPE_DA = 1;

    /**
     * 随访编辑人类型：1:健管，2:患者
     */
    public static final int FLOW_EDIT_TYPE_DA = 1;
    public static final int FLOW_EDIT_TYPE_PATIENT = 2;

    /**
     * 随访类型 1 工单 2 量表 3 检查单
     */
    public static final int FLOW_UP_TYPE_WORK_ORDER = 1;
    public static final int FLOW_UP_TYPE_SURVEY = 2;
    public static final int FLOW_UP_TYPE_CHECKLIST = 3;

    /**
     * 临观子表完成度状态标识：0-无临观子表  1 进行中 2 已完成
     * 新： 临观标识：0-平台  1-临观
     */
    public static final int PLAN_PLATFORM = 0;
    public static final int PLAN_ACTIVITY = 1;

    /**
     * 临观完成度 0-完成一半  1-完成
     */
    public static final int ACTIVITY_COMPLETE_HALF = 0;
    public static final int ACTIVITY_COMPLETE_FINISH = 1;

    /**
     * 随访类型 0：平台 1：临观 2：医生
     */
    public static final int PLAN_TYPE_PLATFORM = 0;
    public static final int PLAN_TYPE_ACTIVITY = 1;
    public static final int PLAN_TYPE_DOCTOR = 2;

}
