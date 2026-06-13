package com.drstrong.health.assistant.constants;

/**
 * @author liping
 * @since 2021/12/23
 */
public class WorkOrderConstant {

    /**
     * 阶段: 2：诊前，3：诊中，4：诊后，1：其他
     */
    public static final int STAGE_PRE = 2;

    public static final int STAGE_ON = 3;

    public static final int STAGE_AFTER = 4;

    public static final int STAGE_OTHER = 1;

    /**
     * 使用状态：1：开启，0：禁用
     */
    public static final int USE_STATUS_ALLOW = 1;

    public static final int USE_STATUS_NOT_ALLOW = 0;

    /**
     * 待提醒人类型：0：患者，1：医生
     */
    public static final int TO_BE_REMINDED_TYPE_PATIENT = 0;

    public static final int TO_BE_REMINDED_TYPE_DOCTOR = 1;

    /**
     * 工单状态：1：待分配 2 待处理 3 处理中 4 已完成 5 已失效 6 已转交
     */
    public static final int ORDER_STATUS_WAIT_ALLOCATE = 1;

    public static final int ORDER_STATUS_WAIT_HANDLE = 2;

    public static final int ORDER_STATUS_HANDLE = 3;

    public static final int ORDER_STATUS_COMPLETE = 4;

    public static final int ORDER_STATUS_INVALID = 5;

    public static final int ORDER_STATUS_TRANSFER = 6;

    /**
     * 搜索类型：1：医生/患者姓名 2：工单ID
     */
    public static final int SEARCH_TYPE_NAME = 1;

    public static final int SEARCH_TYPE_ORDER_ID = 2;

    /**
     * 坐班状态：0：坐班中 1：休息
     */
    public static final int SHIFT_STATUS_WORK = 0;

    public static final int SHIFT_STATUS_REST = 1;

    /**
     * 转交标识：0-未转交，1-转交
     */
    public static final int NOT_TRANSFER_FLAG = 0;

    public static final int TRANSFER_FLAG = 1;

    /**
     * 请求类型 ： 1-工作台查询
     */
    public static final int WORK_ORDER_REQUEST_LIST = 1;

    /**
     * 默认群组id
     */
    public static final String DEFAULT_GROUP_ID = "0";

    /**
     * 医生名单类型 0 黑名单 1 白名单
     */
    public static final int BLACK_LIST = 0;

    public static final int WHITE_LIST = 1;


    /**
     * 医生名单类型 0 销售黑名单  1 健管黑名单
     */
    public static final int BD_BLACK_LIST = 0;

    public static final int DA_BLACK_LIST = 1;

    /**
     * 转交标识：0-未转交，1-转交
     */
    public static final int NO_TRANSFER = 0;
    public static final int TRANSFER = 1;

    /**
     * 转交标识描述
     */
    public static final String NO_TRANSFER_DESC = "未转交";
    public static final String TRANSFER_DESC = "已转交";


    public static final String PAY_WAIT_RECEIVE = "(付费)";
    public static final String FREE_WAIT_RECEIVE = "(免费)";

    public static final Integer CREATETYPE_DOCTOR_ASSISTANT = 1;
    public static final Integer CREATETYPE_PATIENT = 2;

    public static final String DOCTOR_DA_GROUP_NAME = "%s医生的医助群";

    public static final long ZERO_LONG = 0L;

    public static final long ONE_LONG = 1L;

    public static final Integer FOUR_INTEGER = 4;

    public static final Integer ONE_INTEGER = 1;

    public static final Integer ZERO_INTEGER = 0;

    public static final Integer THREE_INTEGER = 3;

    public static final Integer SIX_INTEGER = 6;

    public static final Integer SEVEN_INTEGER = 7;

    public static final String SYSTEM = "系统";

    public static final String JG = "健管";

    public static final Integer NEGATIVE_ONE_INTEGER = -1;

    public static final String ASSISTANTCREATEEVENT = "assistantCreateEvent";

    public static final String WORKORDERTASK = "请确认协助患者向医生确认明日是否能正常复诊";

    public static final Integer SUCCESS_CODE = 200;

    public static final String DATA = "data";

    public static final String CODE = "code";

    public static final String WORKORDER_INVALID_REASON = "发起售后触发工单失效";
    public static final String WORKORDER_INVALID_EFFECTIVENESS_TRACK = "生成疗效反馈工单，失效疗效跟踪工单";

}
