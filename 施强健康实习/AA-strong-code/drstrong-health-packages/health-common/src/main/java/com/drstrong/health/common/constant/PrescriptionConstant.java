package com.drstrong.health.common.constant;

import java.util.Arrays;
import java.util.List;

public class PrescriptionConstant {
    public static final List<String> useModeList = Arrays.asList("外敷", "外用");

    /**
     * 正常状态
     */
    public static final int NORMAL_STATUS = 0;

    /**
     * 线上处方类型
     */
    public static final int PRES_ONLINE = 0;

    /**
     * 线下处方类型
     */
    public static final int PRES_OFFLINE = 1;


    /**
     * 无处方类型：医生随访
     */
    public static final int PRES_NONE_DOCTOR_FOLLOW_UP = 4;

    /**
     * 治疗状态：待判定
     */
    public static final int CURE_STATUS_INIT = 0;

    /**
     * 治疗状态：治疗中
     */
    public static final int CURE_STATUS_CURING = 1;

    /**
     * 治疗状态：治愈
     */
    public static final int CURE_STATUS_CURED = 2;

    /**
     * 治疗状态：失访
     */
    public static final int CURE_STATUS_LOST = 3;

    /**
     * 治疗状态：无效
     */
    public static final int CURE_STATUS_INVALID = 4;

    /**
     * 治疗状态：有效
     */
    public static final int CURE_STATUS_VALID = 5;

    /**
     * 结算状态：待结算
     */
    public static final int ACCOUNT_STATUS_INIT = 0;

    /**
     * 结算状态：不结算
     */
    public static final int ACCOUNT_STATUS_INVALID = 1;

    /**
     * 结算状态：确定结算
     */
    public static final int ACCOUNT_STATUS_CONFIRM = 2;

    /**
     * 销售端订单状态 无标识（无关联活动且非推荐处方）
     */
    public static final int ORDER_NO_SIGN = 0;

    /**
     * 销售端订单状态 推荐-修改（无关联活动且推荐处方有修改）
     */
    public static final int ORDER_RECOM_MODIFIED = 1;

    /**
     * 销售端订单状态 推荐-无修改（无关联活动且推荐处方无修改）
     */
    public static final int ORDER_RECOM_UNMODIFIED = 2;

    /**
     * 销售端订单状态 临观-治疗中（有关联活动且临观状态为治疗中）
     */
    public static final int ORDER_ACTIVITY_CURING = 3;

    /**
     * 销售端订单状态 临观-有效/无效/失访/治愈-待结算/不结算/确认结算（有关联活动且临观状态为结束）
     */
    public static final int ORDER_ACTIVITY_END = 4;

    /**
     * 活动处方
     */
    public static final int PRES_ACTIVITY_EXIST = 1;

    /**
     * 非活动处方
     */
    public static final int PRES_ACTIVITY_NOT_EXIST = 0;

    /**
     * 活动处方类型0活动处方，1非活动处方
     */
    public static final int YES_PRES_ACTIVITY = 0;

    /**
     * 活动处方类型0活动处方，1非活动处方
     */
    public static final int NO_PRES_ACTIVITY = 1;

    /**
     * 处方未购
     */
    public static final int NOT_BUY = 0;

    /**
     * 处方已全部购买
     */
    public static final int ALL_BUY = 1;

    /**
     * 处方已下单（未回调）
     */
    public static final int ORDER = 2;

    /**
     * 处方部分购买
     */
    public static final int PART_BUY = 3;

    /**
     * 处方已取消
     */
    public static final int CANCEL = 4;

    /**
     * 中台事件-处方状态: 0:未购,已全部购买,已下单,部分购买,已取消
     */
    public static final int EVENT_COMMON = 0;

    /**
     * 中台事件-处方状态: 1:已作废,已失效
     */
    public static final int EVENT_INVALID = 1;

    /**
     * 中台事件-处方状态: 1:已作废
     */
    public static final int EVENT_RECOM_CANCEL = 1;

    /**
     * 中台事件-处方状态: 2:已失效
     */
    public static final int EVENT_RECOM_INVALID = 2;

}
