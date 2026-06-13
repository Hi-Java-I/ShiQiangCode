package com.drstrong.health.common.constant;

/**
 * @author liping
 * @version 1.0
 * @title DaWarningTipConstant
 * @description 健管预警提醒constant类
 * @create 2023/11/23
 */
public class DaWarningTipConstant {

    /**
     * 预警类型：1-超2小时工单未分配，2-超3次工单未处理
     */
    public static final int WARNING_TYPE_NOT_ALLOCATE = 1;
    public static final int WARNING_TYPE_NOT_HANDLE = 2;

    /**
     * 获取上下午标识：1-上午，2-下午
     */
    public static final int MORNING_FLAG = 1;
    public static final int AFTERNOON_FLAG = 2;

    /**
     * 预警提醒列表信息
     */
    public static final String CONTINUE_UNTREATED_WARNING = "因有待处理工单达到10分钟时效，超过3次未处理，导致工单回滚工单池，系统已强制下线处理将登录状态调整为休息。";
    public static final String WORKORDER_NOT_ALLOT_WARNING = "已超2小时未分配。";
    public static final String OVER_TIME_NOT_ALLOT = "共计%d条超时未分配工单：%s";
    public static final String WORK_ORDER_NUM = "%s工单共计%d条";

}
