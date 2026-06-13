package com.drstrong.health.cure.constants;

import java.util.Arrays;
import java.util.List;

/**
 * 业务常量
 */
public class BusinessConstant {
    private BusinessConstant() {
    }

    /**
     * 问诊状态
     */
    public static final class ConsultStatus{
        private ConsultStatus() {
        }

        /**
         * 待问诊（待支付）
         */
        public static final int TO_BE_CONSULTED = 0;
        /**
         * 问诊中
         */
        public static final int CONSULTING = 1;
        /**
         * 自动结束
         */
        public static final int FINISHED = 2;
        /**
         * 24小时未支付，超时自动取消
         */
        public static final int AUTO_CANCELED = 3;
        /**
         * 医生主动取消
         */
        public static final int DOCTOR_CANCELED = 4;

        /**
         * 待接诊/待确认
         */
        public static final int TO_BE_ACCEPTED = 5;

        /**
         * 医生主动结束
         */
        public static final int DOCTOR_FINISHED = 21;
        /**
         * 医生拒诊结束
         */
        public static final int DOCTOR_REJECT_FINISHED = 22;
        /**
         * 医生超时未接诊结束
         */
        public static final int DOCTOR_ACCEPT_TIMEOUT_FINISHED = 23;
        /**
         * 患者取消
         */
        public static final int PATIENT_CANCELED = 24;

        /**
         * 最终没进行过问诊的状态
         */
        public static final List<Integer> FINAL_NOT_STATUS = Arrays.asList(ConsultStatus.AUTO_CANCELED,ConsultStatus.DOCTOR_CANCELED,ConsultStatus.DOCTOR_REJECT_FINISHED,ConsultStatus.DOCTOR_ACCEPT_TIMEOUT_FINISHED,ConsultStatus.PATIENT_CANCELED);
    }

    /**
     * 问诊发起人类型（2021.9.9需求变更，只有医生才可以发起问诊）
     * （2021.12.23需求变更，医生和患者都可以发起问诊）
     * （2022.06.06需求变更，医生，患者，医助都可以发起问诊）
     */
    public static final class CreatorType{
        private CreatorType(){}

        /**
         * 患者发起
         */
        public static final int PATIENT = 0;
        /**
         * 医生发起
         */
        public static final int DOCTOR = 1;
        /**
         * 医助发起
         */
        public static final int DOCTOR_ASSISTANT = 2;
    }

    /**
     * 问诊类型
     */
    public static final class ConsultType{
        private ConsultType(){}
        /**
         * 图文问诊
         */
        public static final int IMAGE_TEXT = 0;
        /**
         * 音视频问诊
         */
        public static final int AUDIO_VIDEO = 1;
    }
    /**
     * 支付状态
     */
    public static final class PayStatus{
        private PayStatus() {}

        /**
         * 待支付
         */
        public static final int TO_BE_PAID = 0;
        /**
         * 支付成功
         */
        public static final int SUCCEED = 1;
        /**
         * 支付失败
         */
        public static final int FAILED = 2;
        /**
         * 取消支付
         */
        public static final int CANCELED = 3;
    }

    /**
     * 问诊是否免费
     */
    public static final class IsFree{
        private IsFree(){}
        /**
         * 免费
         */
        public static final int FREE = 0;
        /**
         * 收费
         */
        public static final int NO_FREE = 1;
    }

    /**
     * 问诊发起人类型
     */
    public static final class ConsultCreatorType{
        private ConsultCreatorType(){}
        /**
         * 患者发起
         */
        public static final int PATIENT = 0;
        /**
         * 医生发起
         */
        public static final int DOCTOR = 1;
    }

    /**
     * 是否已购买
     */
    public static final class ServicePackPaid{
        private ServicePackPaid() {}

        public static final int PAID = 0;

        public static final int UNPAID = 1;
    }

    /**
     * 问诊是否免费
     */
    public static final class IsDoctorAssistantStart{
        private IsDoctorAssistantStart(){}
        /**
         * 免费
         */
        public static final int NOT_DOCTORASSISTANT_START = 0;
        /**
         * 收费
         */
        public static final int DOCTORASSISTANT_START = 1;
    }

    /**
     * 医助发起问诊返回提示
     */
    public static final class DoctorAssistantStartConsultTip{
        private DoctorAssistantStartConsultTip(){}
        /**
         * 已存在进行中的问诊
         */
        public static final String ALREADY_EXIST_CONSULT = "已存在进行中的问诊";
    }

    /**
     * 问诊支付回调url
     */
    public static final String CONSULT_PAY_CALLBACK = "/cure/pay/callback/consult";


    /**
     * 问诊支付回调url （医患绑定支付回调）
     */
    public static final String CONSULT_PAY_CALLBACK_BIND = "/cure/pay/callback/consult-bind";

    /**
     * 退费回调url
     */
    public static final String REFUND_PAY_CALLBACK = "/cure/refund/callback/consult";

    /**
     * 复诊提醒定时任务回调url
     */
    public static final String SCHEDULE_RE_CONSULT_REMIND_CALLBACK = "/cure/re-consult-remind/send-msg/schedule/callback";

    /**
     * 支付服务名称
     */
    public static final String PAY_SERVICE_NAME = "health-payment";
    /**
     * 支付服务名称
     */
    public static final String NEW_PAY_SERVICE_NAME = "health-mall-payment";
    /**
     * 定时任务服务名称
     */
    public static final String SCHEDULE_SERVICE_NAME = "health-schedule";
    /**
     * 处方服务名称
     */
    public static final String RECOM_SERVICE_NAME = "tuijian";

    /**
     * 支付回调的支付时间格式
     */
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /**
     * 付费问诊使用服务包支付标志
     */
    public static final String USE_SERVICE_PACK = "service_pack";
    /**
     * 问诊存在过期时间1天，单位天
     */
    public static final Long CONSULT_EXIST_EXPIRE_TIME = 1L;
    /**
     * 问诊超时支付小时
     */
    public static final int CONSULT_PAY_TIMEOUT_HOURS = 24;
    /**
     * 问诊有效小时
     */
    public static final int CONSULT_EFFECTIVE_HOURS = 24;
    /**
     * 待接诊有效小时
     */
    public static final int CONSULT_ACCEPT_EFFECTIVE_HOURS = 48;

    public static final String CHINESE_MD_FORMAT = "M月d日HH:mm";
    public static final String HH_MM_FORMAT = "HH:mm";


    public static final String MEDICAL_GUIDE_GROUP_BUSINESS_ID = "-1";
    /**
     * 处方类型：1 西药处方 2 中药处方
     */
    public static final int RECOM_TYPE_WESTERN = 1;
    /**
     * 处方类型：1 西药处方 2 中药处方
     */
    public static final int RECOM_TYPE_CHINESE = 2;

    /**
     * 处方类型：1 西药处方 2 中药处方 3 健康辅助方
     */
    public static final int RECOM_TYPE_HEALTH = 3;

    /**
     * 支付方式
     */
    public static final class PayWay{
        private PayWay(){}
        /**
         * 微信
         */
        public static final int WECHAT = 0;
        /**
         * 支付宝
         */
        public static final int ALIPAY = 1;
        /**
         * 服务包
         */
        public static final int SERVICE_PACK = 10;
    }

    /**
     * 问诊支付订单是否能够取消
     */
    public static final class ConsultPayInfoCanceled{
        private ConsultPayInfoCanceled(){}
        /**
         * 能取消
         */
        public static final int CAN_CANCELED = 0;
        /**
         * 不能取消
         */
        public static final int CAN_NOT_CANCELED = 1;
    }

    /**
     * 复诊提醒项目类型
     */
    public static final class ReConsultRemindItemType{
        private ReConsultRemindItemType(){}
        /**
         * 随访问卷
         */
        public static final int SURVEY = 1;
    }
    /**
     * 复诊提醒状态：0初始状态，1已生成定时任务，2已发送
     */
    public static final class ReConsultRemindStatus{
        private ReConsultRemindStatus(){}
        public static final int INIT = 0;
        public static final int HAVE_GENERATE_TASK = 1;
        public static final int HAVE_SEND = 2;
    }


    /**
     * 复诊项目类型：1只有复诊提醒，2包括随访问卷
     */
    public static final class ItemType{
        private ItemType(){}
        public static final int CONTENT_ONLY = 1;
        public static final int CONTAINS_SURVEY = 2;
    }

    /**
     * 预约状态 0：待联系 1：已联系  2：已取消
     */
    public static final class reserveState{
        private reserveState(){}
        public static final int TO_BE_CONTACTED = 0;
        public static final int CONTACTED = 1;
        public static final int CANCELLED = 2;
    }

    /**
     * 评价状态：0待评价，1已评价
     */
    public static final class EvaluateStatus{
        private EvaluateStatus(){}
        public static final int TO_BE_EVALUATED = 0;
        public static final int EVALUATED = 1;
    }

    /**
     * 线下出诊时间是否打钩：0-未打钩，1-打钩
     */
    public static final class OffLineCureStatus{

        private OffLineCureStatus(){}

        public static final int OFFLINE_CURE_NOT_START = 0;

        public static final int OFFLINE_CURE_START = 1;

    }

    /**
     * 线下出诊时间是否打钩：0-未打钩，1-打钩
     */
    public static final class OffLineCureDayPart{

        private OffLineCureDayPart(){}

        public static final int DAY_MORNING = 0;

        public static final int DAY_AFTERNOON = 1;

    }

    /**
     * 请求端类型：1-医生端
     */
    public static final class QueryTypeItem{

        private QueryTypeItem(){}

        public static final int DOCTOR_QUERY = 1;

    }

    /**
     * 预约状态 0：待确认 1：已完成  2：已取消 3：待就诊 4：待开方
     */
    public static final class ReserveState{
        private ReserveState(){}
        /**
         * 待确认
         */
        public static final int WAIT_CONFIRM = 0;
    }


}
