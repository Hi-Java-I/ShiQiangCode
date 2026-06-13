package com.drstrong.health.common.constant;

import cn.hutool.core.util.StrUtil;

/**
 * @author liping
 * @since 2022/10/11
 */
public class WorkOrderConstant {

    /**
     * 工单状态：0-全部，1-待分配，100-待处理，101-处理中，200-已完成，400-已失效
     * 100101-待分配/处理中
     */
    public static final int ALL_STATUS = 0;
    public static final int TO_BE_ALLOCATE = 1;
    public static final int PENDING_AND_DOING = 100101;
    public static final int PENDING = 100;
    public static final String PENDING_STR = "待处理";
    public static final int DOING = 101;
    public static final String DOING_STR = "处理中";
    public static final int FINISHED = 200;
    public static final String FINISHED_STR = "已完成";
    public static final int INVALID = 400;
    public static final String INVALID_STR = "已失效";
    //
    /**
     * 工单业务类型对应文案
     */
    public static final String PRIVATE_CHAT_STR = "%s患者向你发送了一条私聊";
    public static final String REGISTER_BUILD_STR = "%s医生新增%s患者，3小时仍然未建档";
    public static final String TO_BE_PAY = "处方%s 3h未支付，待提醒患者支付";
    public static final String ORDER_REGISTER = "预约单%s未联系患者，待提醒销售跟进";
    public static final String TODO_BE_PAY = "%s医生向%s患者开具了一个处方，仍未购买";
    public static final String REFUND = "处方%s患者已发起退款，待确认随访计划";
    public static final String REQUIRE_MEDICATION = "%s患者申请了续方，请通知医生处理";

    /**
     * 1私聊工单 2建档工单 3随访确认工单 4疗效追踪工单
     */
    public static final int WORK_ORDER_TYPE_PRIVATE_CHAT = 1;
    public static final String WORK_ORDER_TYPE_PRIVATE_CHAT_STR = "私聊工单";
    public static final int WORK_ORDER_TYPE_REGISTER_BUILD = 2;
    public static final String WORK_ORDER_TYPE_REGISTER_BUILD_STR = "建档工单";
    public static final int WORK_ORDER_TYPE_FOLLOW_UP = 3;
    public static final String WORK_ORDER_TYPE_FOLLOW_UP_STR = "随访确认工单";
    public static final int WORK_ORDER_TYPE_POTENCY_TRACK = 4;
    public static final String WORK_ORDER_TYPE_POTENCY_TRACK_STR = "疗效追踪工单";
    public static final int WORK_ORDER_TYPE_TO_BE_PAY = 5;
    public static final String WORK_ORDER_TYPE_TO_BE_PAY_STR = "处方待购工单";
    public static final int WORK_ORDER_TYPE_REMINDER = 6;
    public static final int WORK_ORDER_TYPE_FOLLOWUP_REMINDER = 33;
    public static final String WORK_ORDER_TYPE_REMINDER_STR = "复诊提醒工单";
    public static final int WORK_ORDER_TYPE_ORDER_REGISTER = 7;
    public static final String WORK_ORDER_TYPE_ORDER_REGISTER_STR = "预约挂号工单";
    public static final int WORK_ORDER_TYPE_WAIT_RECEIVE = 8;
    public static final String WORK_ORDER_TYPE_WAIT_RECEIVE_STR = "待接诊工单";
    public static final int WORK_ORDER_TYPE_REFUND = 9;
    public static final String WORK_ORDER_TYPE_REQUIRE_MEDICATION_STR = "续方预处理工单";
    public static final int WORK_ORDER_TYPE_REQUIRE_MEDICATION = 13;
    public static final String WORK_ORDER_TYPE_REFUND_STR = "退款工单";

    public static final int WORK_ORDER_TYPE_SIGN_FOR = 14;
    public static final String WORK_ORDER_TYPE_SIGN_FOR_STR = "签收工单";

    public static final int WORK_ORDER_TYPE_OPEN_RESERVATION = 15;

    public static final String WORK_ORDER_TYPE_OPEN_RESERVATION_STR = "开通预约工单";

    public static final int WORK_ORDER_TYPE_TOMORROW_CLINIC = 16;

    public static final String WORK_ORDER_TYPE_TOMORROW_CLINIC_STR = "明日就诊工单";

    public static final int WORK_ORDER_TYPE_RESERVE_MEDICAL_RECORD = 17;

    public static final String WORK_ORDER_TYPE_RESERVE_MEDICAL_RECORD_STR = "诊后上传病历工单";

    public static final int WORK_ORDER_TYPE_RESERVE_NOT_COMPLETED = 18;

    public static final String WORK_ORDER_TYPE_RESERVE_NOT_COMPLETED_STR = "预约未就诊工单";

    public static final int WORK_ORDER_TYPE_EFFECTIVENESS = 19;

    public static final String WORK_ORDER_TYPE_EFFECTIVENESS_STR = "疗效判定工单";

    public static final int WORK_ORDER_TYPE_CUSTOM = 20;
    public static final String WORK_ORDER_TYPE_CUSTOM_STR = "自定义工单";

    public static final String BIZ_COMPLETE_EVENT = "bizCompleteEvent";


    public static final int WORK_ORDER_TYPE_SUPPLEMENT_MEDICAL_RECORD = 26;
    public static final String WORK_ORDER_TYPE_SUPPLEMENT_MEDICAL_RECORD_STR = "患者仍未补充诊疗记录，请协助补充";

    public static final int WORK_ORDER_TYPE_PRESCRIPTION_WAIT_PURCHASE_NUM = 41;
    public static final String WORK_ORDER_TYPE_PRESCRIPTION_WAIT_PURCHASE_NUM_STR = "处方待购数量工单";

    public static final int WORK_ORDER_TYPE_PHONE_CONSULT = 42;
    public static final String WORK_ORDER_TYPE_PHONE_CONSULT_STR = "电话咨询待接诊工单";

    /**
     * 工单等级：10-低，20-中，30-高
     */
    public static final int PRIORITY_LOW = 10;
    public static final int PRIORITY_MIDDLE = 20;
    public static final int PRIORITY_HIGH = 30;

    /**
     * 工单来源：1-系统，2-个人
     */
    public static final int SOURCE_SYSTEM = 1;
    public static final int SOURCE_PERSON = 2;

    /**
     * 转交标识：0-未转交，1-转交
     */
    public static final int NO_TRANSFER = 0;
    public static final int TRANSFER = 1;

    /**
     * 回复人类型：1-销售，2-医助
     */
    public static final int REPLY_TYPE_BD = 1;
    public static final int REPLY_TYPE_DA = 2;


    /**
     * WorkOrderType # BD_REPLY 回复人类型：1001-销售
     */
    public static final int BD_REPLY = 1001;

    /**
     * 工单完成子状态：
     * 诊后上传病历工单：1-上传线上病历，2-上传线下病历
     * 开通预约工单：1-设置开通，2-不予处理
     * 预约未就诊工单：1-完成预约单，2-取消预约单
     */
    public static final int COMPLETE_TYPE_A = 1;
    public static final int COMPLETE_TYPE_B = 2;

    /**
     * 健管操作类型
     */
    public static final int OPERATE_TYPE_ROLLBACK_PENDING_NO_DEAL = 1;
    public static final int OPERATE_TYPE_ROLLBACK_DOING_NO_DEAL = 2;
    public static final int OPERATE_TYPE_DEAL = 3;
    public static final int OPERATE_TYPE_TRANSFER = 4;
    public static final int OPERATE_TYPE_COMPLETE = 5;
    public static final int OPERATE_TYPE_REST = 6;

    /**
     * 工单分配标签：1-未处理，2-未处理未完成，3-已处理未完成
     */
    public static final int ALLOCATE_TAG_NOT_DEAL = 1;
    public static final int ALLOCATE_TAG_DEAL_NOT_COMMUNICATE = 2;
    public static final int ALLOCATE_TAG_DEAL_COMMUNICATE = 3;
    /**
     * 工单分配标签：1-未处理，2-未处理未完成，3-已处理未完成
     */
    public static final String ALLOCATE_TAG_NOT_DEAL_STR = "工单未处理";
    public static final String ALLOCATE_TAG_DEAL_NOT_COMMUNICATE_STR = "未处理未完成";
    public static final String ALLOCATE_TAG_DEAL_COMMUNICATE_STR = "已处理未完成";

    /**
     * 下线标识：1-正常坐班状态调整，2-强制下线
     */
    public static final int COMMON_REST = 1;
    public static final int FORCE_REST = 2;

    /**
     * 展示医生在平台使用权限状态值：0-正常，1-停用，2-注销 3-停用、注销
     */
    public static final int WORKORDER_PAGE_DOCTOR_STATUS_COMMON = 0;
    public static final int WORKORDER_PAGE_DOCTOR_STATUS_STOP = 1;
    public static final int WORKORDER_PAGE_DOCTOR_STATUS_CANCEL = 2;
    public static final int WORKORDER_PAGE_DOCTOR_STATUS_STOP_AND_CANCEL = 3;

    /**
     * 工单提示语
     */
    public static final String WORKORDER_AUTO_COMPLETE_TIP_MESSAGE = "工单发生变更：自动完成";
    /**
     * %s%s ->xxx患者/医生xxx工单
     */
    public static final String DEAL_ROLLBACK_TIP_MESSAGE = "待处理的%s%s工单未处理，已回滚工单池重新分配，请保障处理工单的时效性";
    public static final String FINISH_ROLLBACK_TIP_MESSAGE = "处理中的%s%s工单已到未完成时效，已回滚工单池重新分配，请保障处理工单的时效性";

    /**
     * 回滚工单说明
     */
    public static final int PENDING_OVER_TIME = 1;
    public static final int PENDING_OVER_THREE_TIME = 2;
    public static final int DEAL_TO_REST = 3;
    public static final int DOING_OVER_THRESHOLD_VALUE = 4;
    public static final int DOING_OVER_TIME = 5;
    public static final int DOING_SUSPEND_ROLLBACK = 6;
    public static final String PENDING_OVER_TIME_STR = "超时10分钟";
    public static final String PENDING_OVER_THREE_TIME_STR = "3次未处理";
    public static final String DEAL_TO_REST_STR = "休息";
    public static final String DOING_OVER_THRESHOLD_VALUE_STR = "超过100阈值";
    public static final String DOING_OVER_TIME_STR = "超时3小时";
    public static final String DOING_SUSPEND_ROLLBACK_STR = "挂起回滚";
    public static final String ROLLBACK_RETAIL = "%s-%s";

    public static final String PATIENT_NAME_TYPE = "%s患者";
    public static final String DOCTOR_NAME_TYPE = "%s医生";

    public static final String NO_PROCESSOR_NAME = "-";
    public static final String OVERTIME_INVALID = "工单已超时失效";
    public static final String WORKORDER_AUTO_INVALID_TIP_MESSAGE = "工单发生变更：失效";
    public static final String SYSTEM_OPERATE_ACCOUNT = "系统";
    public static final Long NO_BELONG_USER_ID = 0L;

    /**
     * 触发复诊核销工单业务源：1-扫码，2-问诊，4-续方，5-扫码且上传诊疗记录，6-扫码未上传门诊病历
     */
    public static final int BUSINESS_SOURCE_SCAN = 1;
    public static final int BUSINESS_SOURCE_CURE_CONSULT = 2;
    public static final int BUSINESS_SOURCE_XUFANG = 4;
    public static final int BUSINESS_SOURCE_SCAN_UPLOAD_PATIENT_DISEASE = 5;
    public static final int BUSINESS_SOURCE_SCAN_NOT_UPLOAD_PATIENT_DISEASE = 6;
    public static final String BUSINESS_SOURCE_SCAN_UPLOAD_PATIENT_DISEASE_STR = "扫码且上传门诊病历";
    public static final String BUSINESS_SOURCE_CURE_CONSULT_STR = "线上发起问诊申请";
    public static final String BUSINESS_SOURCE_SCAN_NOT_UPLOAD_PATIENT_DISEASE_STR = "扫码未上传门诊病历";
    public static final String BUSINESS_SOURCE_XUFANG_STR = "线上发起续方申请";

    public static String getBusinessSourceStrByType(int businessSourceType) {
        switch (businessSourceType) {
            case BUSINESS_SOURCE_CURE_CONSULT:
                return BUSINESS_SOURCE_CURE_CONSULT_STR;
            case BUSINESS_SOURCE_XUFANG:
                return BUSINESS_SOURCE_XUFANG_STR;
            case BUSINESS_SOURCE_SCAN_UPLOAD_PATIENT_DISEASE:
                return BUSINESS_SOURCE_SCAN_UPLOAD_PATIENT_DISEASE_STR;
            case BUSINESS_SOURCE_SCAN_NOT_UPLOAD_PATIENT_DISEASE:
                return BUSINESS_SOURCE_SCAN_NOT_UPLOAD_PATIENT_DISEASE_STR;
            default:
                return "";
        }
    }

    public static final class WorkOrderInvalidReason {
        public static final String PATIENT_NO_RESPONSE = "患者未回复";
        public static final String DOCTOR_NO_RESPONSE = "医生未回复";
        public static final String RESERVATION_OVER_TIME = "已超过预设的复诊日期";
        public static final String PRESCRIPTION_OVER_TIME = "中西药处方状态变为已失效、已作废";
        public static final String CURE_CONSULT_OVER_TIME = "问诊单超过48小时失效";
        public static final String CURE_PHONE_CONSULT_OVER_TIME = "电话咨询超过24小时失效";
    }

    public static final class AutoCompleteReason {
        public static final String EFFECT_SCAN_OTHER_FINISH = "有效扫码-非负责该工单的健管确认已就诊即核销复诊预约单";
        public static final String SUPPLEMENT_DOCTOR_SEND_RECOM = "补充诊疗记录-医生开方";
        public static final String SUPPLEMENT_SUBMIT_RECORD = "补充诊疗记录-补充诊疗记录";
        public static final String RECEIVED_DOCTOR_ACCEPT = "待接诊-医生接诊";
        public static final String RECEIVED_DOCTOR_ACCEPT_TIMEOUT = "待接诊-接诊超时自动关闭问诊";
        public static final String RECEIVED_DOCTOR_REFUSE = "待接诊-医生拒诊";
        public static final String RECEIVED_BD_RESPONSE = "待接诊-BD点击已通知医生";
        public static final String RECEIVED_BD_CONTACT_DOCTOR = "待接诊-BD通过私聊联系医生";
        public static final String FOLLOWUP_REMINDER_ALL_CHILDREN_FINISH = "复诊提醒-子待办全部完成";
        public static final String RESERVE_UNCONFIRM_DOCTOR_OR_PATIENT = "复诊日期未确认-医生/患者点击确认";
        public static final String RESERVE_UNCONFIRM_OTHER_DA = "复诊日期未确认-非负责该工单的健管确认/修改复诊日期";
        public static final String RESERVE_DISAGREE_OTHER_DA = "复诊日期不同意-非负责该工单的健管确认/修改复诊日期";
        public static final String RESERVE_TRACE_OTHER_DA = "复诊跟踪-非负责该工单的健管确认/修改复诊日期或确认无需复诊";
        public static final String RESERVE_TRACE_NEW_RESERVE_DATE = "复诊跟踪-患者有新的复诊日期，复诊日期大于当前复诊跟踪工单处理时间";
        public static final String TO_ADD_RESERVE_FINISH = "待添加复诊日期-补充诊疗记录添加了复诊日期";
        public static final String EFFECTIVENESS_EVAL_POSTSALE_DONE = "疗效判定-售后自动完成疗效判定工单";
        public static final String SIGN_FOR_PATIENT_READ = "签收-患者已读系统触发的第一条话术";
        public static final String SIGN_FOR_PATIENT_READ_SMS = "签收-患者已读系统触发的短信";
        public static final String TO_PURCHASE_PRESCRIPTION_INVALID = "待购-处方作废";
        public static final String TO_PURCHASE_PATIENT_BUY = "患者购买处方";
        public static final String TO_PURCHASE_RECOMMEND_STATUS_CHANGE = "处方状态变更";
        public static final String RENEWAL_DOCTOR_NEW_PRESCRIPTION = "续方-医生重新开具处方";
        public static final String RENEWAL_DOCTOR_RESPONSE_APPLY = "续方-医生同意/拒绝续方";
        public static final String PRIVATE_CHAT_REVOKE_ALL_MESSAGE = "私聊-所有消息撤回";
        public static final String PRIVATE_OTHER_FINISH = "私聊-工单在健管处理至结束期间，三方群/私聊群里产生非负责该工单健管/BD消息";
        public static final String CURE_CANCEL_REASAON = "预约单取消";
        public static final String CURE_WRITE_OFF_REASAON = "预约单核销";
    }

    public static void main(String[] args) {
        String noResponseWorkOrderTypes = "1";
        String[] split = noResponseWorkOrderTypes.split(StrUtil.COMMA);
        System.out.println(split.length);
        if (split.length == 0) {
            System.out.println();
        }
    }

}
