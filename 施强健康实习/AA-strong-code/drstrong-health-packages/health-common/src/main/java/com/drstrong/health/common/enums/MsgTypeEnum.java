package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.im.*;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description: 消息类型枚举类
 * @author: xushaohua
 * @date: 2021_8_23
 */
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum MsgTypeEnum {

    /****************************************普通消息 begin ****************************************/
    COMMON(20000, "common", "普通消息"),
    TXT(20001, "txt", "文本"),
    IMG(20002, "img", "图片"),
    AUDIO(20003, "audio", "语音"),
    VIDEO(20004, "video", "视频"),
    FILE(20005, "file", "文件"),
    LOC(20006, "loc", "地理位置"),
    /****************************************普通消息 end ****************************************/


    /****************************************自定义消息 客户端发送 begin ****************************************/
    ILLNESS_CONSULTING(21001, "custom", "病情咨询"),
    /****************************************自定义消息 客户端发送 end ****************************************/


    /****************************************自定义消息 服务端转发 begin ****************************************/
    /**
     * @see OffLineEmrMessage
     */
    OFFLINE_EMR(21002, "custom", "患者上传的线下门诊病历"),

    /**
     * @see OnlineEmrMessage
     */
    ONLINE_EMR(21003, "custom", "医生给病人开具的线上诊断病历"),

    /**
     * @see InvitePreOffLineMessage
     */
    INVITE_PRE_OFFLINE_EMR(21004, "custom", "邀请患者上传预线下病历"),


    /**
     * @see SupplementConsultRecordMessage
     */
    SUPPLEMENT_CONSULT_RECORD(21020, "custom", "补充诊疗记录"),

    /**
     * @see ChineseRecommendMessage
     */
    @Deprecated
    CHINESE_RECOMMEND(22001, "custom", "中药处方"),
    @Deprecated
    CHINESE_RECOMMEND_WAIT_AUTID(22011, "custom", "中药处方待审核"),
    @Deprecated
    CHINESE_RECOMMEND_NOT_PASS(22021, "custom", "中药处方审核不通过"),

    /**
     * @see WesternRecommendMessage
     */
    @Deprecated
    WESTERN_RECOMMEND(22002, "custom", "西药处方"),
    @Deprecated
    WESTERN_RECOMMEND_WAIT_AUDIT(22012, "custom", "西药处方待审核"),
    @Deprecated
    WESTERN_RECOMMEND_NOT_PASS(22022, "custom", "西药处方审核不通过"),

    /**
     * 统一处方消息类型中药、西药、健康辅助方(待审核、审核通过、审核不通)
     */
    PRESCRIPTION_INSTANCE(22110, "custom", "处方实例(通过)"),
    PRESCRIPTION_INSTANCE_WAIT_AUDIT(22111, "custom", "处方实例待审核"),
    PRESCRIPTION_INSTANCE_AUDIT_NOT_PASS(22112, "custom", "处方实例审核不通过"),

    /**
     * @see MedicationRecommendationMessage
     */
    MEDICATION_RECOMMENDATION(22113, "custom", "用药建议"),

    /**
     * @see HealthRecommendMessage
     */
    @Deprecated
    HEALTH_RECOMMEND(22003, "custom", "健康辅助方"),

    /**
     * @see RecommendInvalidMessage
     */
    RECOMMEND_INVALID(22004, "custom", "处方作废"),

    /**
     * @see RemainRecommendFailedMessage
     */
    REMAIN_RECOMMEND_FAILED(22005, "custom", "续方失败"),

    /**
     * @see RemainRecommendApplyMessage
     */
    REMAIN_RECOMMEND_APPLY(22006, "custom", "续方申请"),

    /**
     * @see SurveyFormMessage
     */
    DOCTOR_SURVEY(23001, "custom", "医生随访问卷"),

    /**
     * @see SurveyFormMessage
     */
    HEALTH_ASSISTANT_SURVEY(23002, "custom", "健康管家随访问卷"),

    /**
     * @see SurveyFormMessage
     */
    HEALTH_ASSISTANT_FOLLOW_UP_SURVEY(23009, "custom", "健康管家随访问卷-单病种随访"),

    /**
     * @see SurveyFormMessage
     */
    HEALTH_DOCTORHELPER_SURVEY(23003, "custom", "辅助医生随访问卷"),

    /**
     * @see SurveyFormMessage
     */
    PC_HEALTH_ASSISTANT_SURVEY(23008, "custom", "PC医助随访问卷"),

    /**
     * @see SurveyResultMessage
     */
    PATIENT_FILL_SURVEY(23003, "custom", "患者随访问卷结果"),

    /**
     * @see DoctorGuidanceMessage
     */
    DOCTOR_GUIDANCE(23004, "custom", "医生指导意见"),

    /**
     * @see SurveyPlanMessage
     */
    SURVEY_PLAN(23005, "custom", "诊后随访计划"),

    /**
     * @see PayInfoMessage
     */
    PAYMENT_NOTICE(24000, "custom", "支付订单消息"),

    /**
     * @see PaySuccessMessage
     */
    PAYMENT_SUCCESS(24001, "custom", "支付成功消息"),

    /**
     * @see RefundMessage
     */
    REFUND(24002, "custom", "医生未响应，退费消给患者消息"),

    /**
     * @see PayInfoMessage
     */
    PAYMENT_NOTICE_BY_DOCTOR_ASSISTANT(24003, "custom", "支付订单消息(医助发起问诊)"),

    /**
     * @see PayInfoMessage
     */
    PAYMENT_NOTICE_BY_PATIENT(24004, "custom", "支付订单消息(患者发起问诊待支付)"),

    /**
     * @see AutoCanceledConsultMessage
     */
    AUTO_CANCEL_CONSULT(24100, "custom", "超时自动取消"),

    /**
     * @see GroupNoticeMessage
     */
    AGREE_JOIN_TEAM(26001, "custom", "xx同意了xx医生/医助加入了团队"),
    REMOVE_TEAM_MEMBER(26002, "custom", "xx医生/医助被移除了团队"),
    EXIT_TEAM(26003, "custom", "xx医生/医助退出了团队"),
    ADD_TEAM_ADMIN(26004, "custom", "xx医生/医助被设为团队管理员"),
    CANCEL_TEAM_ADMIN(26005, "custom", "xx医生/医助被取消团队管理员"),
    ADD_TEAM_INSTRUCTOR(26006, "custom", "xx医生被设为团队上级专家"),

    /**
     * @see PresOfflineObservationMessage
     */
    PRES_OFFLINE_OBSERVATION(27001, "custom", "线下处方观察"),

    /**
     * @see ChecklistUploadMessage
     */
    CHECKLIST_UPLOAD(27002, "custom", "检查单上传"),

    /**
     * @see ChecklistDetailMessage
     */
    CHECKLIST_DETAIL(27003, "custom", "检查单详情"),

    /**
     * @see MedicalConditionDescriptionMessage
     */
    MEDICAL_CONDITION_DESCRIPTION(27004, "custom", "病情描述"),

    /**
     * @see ReConsultRemindToPatient
     */
    RE_CONSULT_REMIND_TO_PATIENT(23006, "custom", "医生定时给患者发送的复诊提醒"),
    /**
     * @see SurveyResultMessage
     */
    RE_CONSULT_REMIND_TO_DOCTOR(23007, "custom", "患者回复医生的复诊提醒"),

    /**
     * @see DoctorRelationSurveyMessage
     */
    DOCTOR_RELATION_SURVEY(23010, "custom", "医生关联量表"),

    /**
     * @see ScaleResultMessage
     */
    SCALE_RESULTS_CARD(23020, "custom", "患者量表结果卡片"),

    /**
     * @see FillConsultEvaluationMsg
     */
    FILL_CONSULT_EVALUATE(29001, "custom", "问诊结束时，自动给患者推送问诊评价填写消息"),
    /**
     * @see FillHealthInfoMsg
     */
    FILL_HEALTH_INFO(29002, "custom", "患者首次扫码注册后，自动给患者推送健康档案填写消息"),

    /**
     * @see OfflineRegistrationMessage
     */
    INITIATE_OFFLINE_REGISTRATION(29003, "custom", "复诊预约"),
    COMPLETE_OFFLINE_REGISTRATION(29004, "custom", "复诊预约结果"),

    CANCEL_CURE_RESERVE(29006, "custom", "复诊预约取消"),

    PUSH_CHAT_SUMMARY(29005, "custom", "推送聊天小结"),

    PUSH_AI_CHAT_SUMMARY(29011, "custom", "推送AI聊天小结"),

    PUSH_GUIDE_CHAT_SUMMARY(29008, "custom", "推送导诊结果小结"),

    OFFLINE_CASE(29007, "custom", "患者注册提醒上传就诊病历"),
    REQUEST_FOR_FOLLOW_UP_APPOINTMENT(29009, "custom", "复诊预约申请"),
    REVISION_TIME_OF_FOLLOW_UP_APPOINTMENT(29010, "custom", "复诊预约修改时间"),

    /**
     * @see RevisitAppointmentConfirmMessage
     */
    REVISIT_APPOINTMENT_CONFIRM(29020, "custom", "确认复诊日期, 生成复诊预约单"),
    REVISIT_APPOINTMENT_DOCTOR_TODO(29021, "custom", "待医生确认复诊预约单"),
    /**
     * 医生确人BD发起的预约单场景
     */
    REVISIT_APPOINTMENT_PATIENT_TODO(29022, "custom", "待患者确认复诊预约单"),
    /**
     * 医生主动上传补充诊疗记录
     */
    REVISIT_APPOINTMENT_PATIENT_TODO_EMR(29023, "custom", "待患者确认复诊预约单"),
    /**
     * BD主动上传补充诊疗记录
     */
    REVISIT_APPOINTMENT_PATIENT_TODO_BD(29024, "custom", "待患者确认复诊预约单"),


    /**
     * @see PennantRewardRecordMessage
     */
    PENNANT_REWARD_RECORD(29101, "custom", "赠送锦旗卡片消息"),

    /**
     * @see DoctorCardMessage  消息类型：医生名片
     */
    DOCTOR_CARD(29201, "custom", "医助推荐医生名片"),

    /**
     * @see EfficacyTrackingMessage 疗效跟踪卡片消息-待评价
     */
    EFFICACY_TRACKING_TO_BE_EVALUATED(29301, "custom", "疗效跟踪待评价"),

    /**
     * @see EfficacyTrackingMessage 疗效跟踪卡片消息-已评价
     */
    EFFICACY_TRACKING_EVALUATED(29302, "custom", "疗效跟踪已评价"),

    /**
     * @see EfficacyFeedbackMessage 疗效反馈卡片消息-待评价
     */
    EFFICACY_FEEDBACK_TO_BE_EVALUATED(29501, "custom", "疗效反馈待评价"),

    /**
     * @see EfficacyFeedbackMessage 疗效反馈卡片消息-已评价
     */
    EFFICACY_FEEDBACK_EVALUATED(29502, "custom", "疗效反馈已评价"),

    /**
     * @see SatisfactionEvaluationMessage 满意度评价-待评价
     */
    SATISFACTION_WAIT_EVALUATION(29401, "custom", "满意度待评价"),

    /**
     * @see SatisfactionEvaluationMessage 满意度评价-已评价
     */
    SATISFACTION_EVALUATION(29402, "custom", "满意度已评价"),

    /**
     * @see ShareDiseaseCaseMessage
     */
    SHARE_DISEASE_CASE(29500, "custom", "分享病例"),


    PATIENT_CASE_INFO(29600, "custom", "医生团队分享病例"),


    /**
     * @see MultMessage
     */
    MULT_MSG(29999, "custom", "多选消息"),
    /****************************************自定义消息 服务端转发 end ****************************************/


    /****************************************系统消息 服务端转发 begin ****************************************/
    /**
     * @see SystemMessage
     */
    CONSULT_START(25001, "custom", "问诊开始"),
    CONSULT_END(25002, "custom", "问诊结束"),
    DOCTOR_CANCEL_CONSULT(25003, "custom", "医生取消问诊"),
    SAY_HELLO_2_PATIENT(25005, "custom", "扫码创建群组，发送打招呼消息"),
    DOCTOR_NOT_REPLY_AFTER_PATIENT_PAID(25006, "custom", "患者支付后，医生1小时内未响应"),
    ASSISTANT_JOIN_PRIVATE_CHAT_GROUP(25007, "custom", "DB进入私聊群"),
    PATIENT_BIND_DOCTOR(25008, "custom", "%s患者与%s医生建立绑定关系"),
    PATIENT_BIND_DOCTOR_NEW(25009, "custom", "绑定医生成功，您可直接发起问诊～"),
    MEDICAL_GUIDE_CLOSE(25010, "custom", "导诊服务结束，后续如有任何问题，请咨询专属医助～"),
    /****************************************系统消息 服务端转发 end ****************************************/

    ASSISTANT_WORK_ALLOCATION(280001, "custom", "工单分配后，发给医助的刷新消息"),

    ASSISTANT_WARNING_TIP(280002, "custom", "预警提醒消息弹框"),

    ASSISTANT_FORCE_REST(280003, "custom", "医生助手强制下线"),

    DOING_WORK_ORDER_ROLLBACK(280004, "custom", "处理中工单超出阈值回滚工单"),

    ASSISTANT_ROLL_BACK_PENDING_WORK_ORDER(280005, "custom", "医助待处理工单回滚"),

    ASSISTANT_AUTO_REST_OPEN(280006, "custom", "医生助手自动休息开启"),

    ASSISTANT_AUTO_REST_CLOSE(280007, "custom", "医生助手自动休息关闭"),

    ASSISTANT_PATIENT_BIND_DOCTOR(280008, "custom", "患者绑定医生"),

    TIMELY_WORKORDER_ALLOT_TIP(280009, "custom", "及时工单分配弹框"),
    /****************************************透传消息 服务端转发 begin ****************************************/
    AFTER_SCAN_TO_DOCTOR(30001, "cmd", "患者扫码后，发给医生的透传消息"),
    BIND_RECOMMEND_DOCTOR(30002, "cmd", "绑定推荐医生，发给医生的透传消息"),

    /**
     * 刷新医生待办透传消息
     */
    REFRESH_DOCTOR_BACKLOG(31001, "cmd", "刷新医生待办，发给医生的透传消息"),


    CMD_APPLY_JOIN_GROUP(40001, "cmd", "申请入群后，发给群主的透传消息"),

    CMD_AGREED_JOIN_GROUP(40002, "cmd", "被同意入群后，发给申请者的透传消息"),

    CMD_REFUSED_JOIN_GROUP(40003, "cmd", "被拒绝入群后，发给申请者的透传消息"),

    CMD_REMOVE_GROUP_NUMBER(40004, "cmd", "群主移除群成员后，发给群成员的透传消息"),

    CMD_EXIT_GROUP(40005, "cmd", "成员主动退群后，发给群主的透传消息"),

    CMD_DISMISS_GROUP(40006, "cmd", "群主解散群后，发给所有群成员的透传消息"),

    CMD_MEMBER_EXIT_GROUP(40007, "cmd", "成员主动退群后，发给所有群成员的透传消息"),

    CMD_MEMBER_BE_REMOVED_GROUP(40008, "cmd", "成员被移除群成员后，发给所有群成员的透传消息"),

    CMD_UPDATE_PRESCRIPTION_AUDIT_STATUS(40009, "cmd", "修改治疗方案审核状态"),

    AI_GENERATING_IN_PROGRESS_NOTICE(40010, "cmd", "AI生成中通知"),

    CMD_UPDATE_AUTO_REQUIRE_PRESCRIPTION_AUDIT_STATUS(40011, "cmd", "自动续方审核通过后刷新续方详情状态"),

    CMD_RECOMMEND_INVALID(40012, "cmd", "处方作废透传提醒"),

    CMD_REFRESH_CONSULT_TIMES(40015, "cmd", "通知客户端刷新付费问诊咨询次数"),

    MEETING_INVITATION(40016, "cmd", "会议邀请"),

    /****************************************透传消息 服务端转发 end ****************************************/

    /****************************************服务端新系统消息，服务处理各端展示消息内容 begin ****************************************/
    /**
     * @see System50Msg
     */
    PATIENT_SCAN_DOCTOR_QR_CODE(50001, "custom", "患者首次扫描医生二维码"),
    PATIENT_START_CONSULT_1H_NOT_PAY(50002, "custom", "患者发起付费问诊后，1小时内未支付"),
    PATIENT_START_CONSULT_TIMEOUT_NOT_PAY(50003, "custom", "患者发起付费问诊后，超时未支付"),
    /**
     * @see System50ConsultMsg
     */
    PATIENT_START_FREE_CONSULT(50004, "custom", "患者发起免费问诊，等待医生接诊"),
    PATIENT_START_CONSULT_PAID(50005, "custom", "患者发起付费问诊，并支付成功"),
    /**
     * @see System50Msg
     */
    DOCTOR_NOT_ACCEPT_CONSULT_AFTER_47H(50006, "custom", "医生未接诊（患者付费）后，47小时内未接诊"),
    DOCTOR_NOT_ACCEPT_FREE_CONSULT_AFTER_47H(50007, "custom", "医生未接诊（免费）后，47小时内未接诊"),
    DOCTOR_ACCEPT_CONSULT_BUT_1H_NO_REPLY(50008, "custom", "医生接诊（付费）后，1小时内未响应患者"),
    DOCTOR_ACCEPT_FREE_CONSULT_BUT_1H_NO_REPLY(50009, "custom", "医生接诊（免费）后，1小时内未响应患者"),
    DOCTOR_ACCEPT_FREE_CONSULT_TIMEOUT(50010, "custom", "医生48小时内未接诊（免费）"),
    DOCTOR_ACCEPT_CONSULT_TIMEOUT(50011, "custom", "医生48小时内未接诊（付费）"),
    DOCTOR_ACCEPT_CONSULT(50012, "custom", "医生接诊"),
    DOCTOR_ACCEPT_FREE_CONSULT_BUT_NOT_REPLY(50013, "custom", "医生接诊（免费）,直到结束未回复患者"),
    DOCTOR_ACCEPT_CONSULT_BUT_NOT_REPLY(50014, "custom", "医生接诊（付费）,直到结束未回复患者"),
    DOCTOR_REJECT_FREE_CONSULT(50015, "custom", "医生拒诊（免费）"),
    DOCTOR_REJECT_CONSULT(50016, "custom", "医生拒诊（付费）"),
    REMIND_DOCTOR_INCREASE_CONSULTATION(50017, "custom", "提醒医生增加咨询"),
    DOCTOR_INCREASE_CONSULTATION(50018, "custom", "医生增加咨询"),
    PATIENT_RENEW_CONSULTATION(50019, "custom", "患者续费图文咨询"),
    PATIENT_PROFILE_MEDIA_CONSULTATION(50020, "custom", "图文咨询"),
    CONSULT_RESERVATION(50021, "custom", "咨询预约"),
    CONSULT_RESERVATION_TIME_OUT_NOT_CONFIRMED(50022, "custom", "咨询预约超时提醒"),
    CONSULT_RESERVATION_NORMAL_TERMINATION(50025, "custom", "电话咨询结束"),

    CONSULT_REMIND_SET_SUCCESS(50100, "custom", "医助成功设置问诊提醒"),
    CONSULT_REMIND_CONTENT(50101, "custom", "问诊提醒具体消息内容"),

    DOCTOR_ASSISTANT_START_PAY_CONSULT(50200, "custom", "医助发起付费问诊"),
    PRIVATE_CHAT_EVENT_REMIND_PATIENT(50201, "custom", "患者私聊BD，超过15分钟无人回复，生成BD回复工单时，群聊中推送默认安抚文案"),
    MEDICAL_GUIDE_REMIND_PATIENT(50202, "custom", "导诊导医群，患者发送消息，提示患者更换医助私聊群咨询问题"),
    DOCTOR_PRIVATE_CHAT_EVENT_REMIND_PATIENT(50203, "custom", "医生私聊BD，超过15分钟无人回复，生成BD回复工单时，群聊中推送默认安抚文案"),
    PRESCRIPTION_NOT_PAY_REMIND(50204, "custom", "处方未购,群聊中推送默认文案"),

    PATIENT_UPLOAD_PRE_PATIENT_DISEASE(50300, "custom", "患者上传预线下病历私聊群提示语"),

    BD_SUPPLEMENT_PATIENT_DISEASE(50301, "custom", "医助完善线下病历三方群提示语"),

    DA_SUPPLEMENT_PATIENT_DISEASE(50302, "custom", "健管完善线下病历三方群提示语"),
    JOIN_FULL_COURSE_SERVICES(50303, "custom", "患者加入全病程服务"),
    INVITE_PATIENT_JOIN_FULL_COURSE_SERVICES(50304, "custom", "邀请患者加入全病程"),
    /**
     * @see SystemSuggestJoinGroupMsg
     */
    SUGGEST_PATIENT_JOIN_GROUP(50400, "custom", "推荐患者进入临观组"),

    RECOMMEND_PLAN_END_TIME_DISEASE(50550, "custom", "医生设置处方复诊提醒提示语"),

    SUGGEST_PATIENT_JOIN_CARD(50551, "custom", "医生设置处方复诊提醒卡片"),


    /**
     * @see System50Msg
     */
    RESERVED_DOCTOR_TO_CONFIRM(50601, "custom", "待医生确认预约单"),
    RESERVED_PATIENT_TO_CONFIRM(50602, "custom", "待患者确认预约单"),
    RESERVED_DOCTOR_REFUSE(50603, "custom", "医生不同意预约单"),
    RESERVED_PATIENT_REFUSE(50604, "custom", "患者不同意预约单"),
    RESERVED_NEED_NOT_CONSULTATION(50605, "custom", "无需复诊"),
    /**
     * BD主动发起
     */
    RESERVED_PATIENT_TO_CONFIRM_BD(50606, "custom", "待患者确认预约单"),

    TEXT_CONTAIN_PHONE(50500, "custom", "文本消息(包含手机号)"),
    AI_GUIDE_MSG(50501, "custom", "AI导诊消息"),
    BD_COMING_GUIDE(50502, "custom", "BD来到患者导诊群"),
    CARD_MESSAGE(50503, "custom", "第一次扫码绑定五要素"),
    /**
     * 预约挂号发送卡片
     */
    APPOINT_REGISTER_CARD(50607, "custom", "预约挂号单"),
    SEND_CASE_TO_TEAM_LEADER(50701, "custom", "发送病例给团长查看"),
    TEAM_LEADER_READ_CASE(50702, "custom", "团长已读病例"),

    /**
     * 智能体
     */
    AI_AGENT_PRESCRIPTION_WAIT_BUY(50800, "custom", "智能体消息"),

    /**
     * 结束咨询卡片消息类型
     */
    END_CONSULT_CARD(50900, "custom", "结束咨询卡片"),
    ;


    /****************************************服务端新系统消息，服务处理各端展示消息内容 end ****************************************/

    private Integer businessType;

    private String emType;

    private String desc;

    MsgTypeEnum(Integer businessType, String emType, String desc) {
        this.businessType = businessType;
        this.emType = emType;
        this.desc = desc;
    }

    public Integer getBusinessType() {
        return businessType;
    }

    public String getText() {
        return emType;
    }

    public String getDesc() {
        return desc;
    }

    @JsonCreator
    public static MsgTypeEnum getByBusinessType(Integer businessType) {
        for (MsgTypeEnum typeEnum : MsgTypeEnum.values()) {
            if (typeEnum.getBusinessType().equals(businessType)) {
                return typeEnum;
            }
        }
        return null;
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getBusinessType(), value)).findFirst()
                .map(MsgTypeEnum::getDesc).orElse(CharSequenceUtil.EMPTY);
    }

    public static List<MsgTypeEnum> getMsyType(String emType) {
        return Arrays.stream(MsgTypeEnum.values()).filter(i -> Objects.equals(emType, i.emType)).collect(Collectors.toList());
    }

    public static List<MsgTypeEnum> getMsyTypeNotCmd() {
        return Arrays.stream(MsgTypeEnum.values()).filter(i -> !Objects.equals("cmd", i.emType)).collect(Collectors.toList());
    }

    public static List<MsgTypeEnum> getMsgTypeNotCmdNotIn(List<Integer> businessType) {
        return Arrays.stream(MsgTypeEnum.values()).filter(i -> !Objects.equals("cmd", i.emType) && !businessType.contains(i.getBusinessType())).collect(Collectors.toList());
    }

}
