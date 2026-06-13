package com.drstrong.health.user.enums;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

/**
 * 用户来源枚举
 */
@Getter
public enum UcUserSourceEnum {
    /**
     *
     */
    DEFAULT(-1, "默认"),
    UNKNOWN(0, "未知"),
    JIE_LUO_XUAN(1, "MCN机构(解螺旋)"),

    WECHAT_OFFICIAL_ACCOUNT(2, "微信公众号"),

    WECHAT_DOCTOR_CODE(21, "医生二维码"),
    WECHAT_BD_DOCTOR_CODE(22, "BD端医生二维码"),
    WECHAT_PATIENT_DOCTOR_CODE(23, "患者端医生二维码"),
    WECHAT_DOCTOR_TEAM_CODE(24, "医生团队邀请患者二维码"),
    WECHAT_DOCTOR_HELPER_CODE(25, "医生辅助账号邀请患者二维码"),
    WECHAT_BD_ACCOMPANY_DOCTOR_CODE(26, "BD端陪诊医生二维码"),
    WECHAT_BD_PAYMENT_DOCTOR_CODE(27, "BD端支付处方二维码"),
    BD_SMS_REGISTER_LINK(28, "BD端短信注册链接"),
    BD_PAYMENT_LINK(29, "BD端支付链接"),
    PATIENT_MEDICATION_ADVICE_DETAIL_CODE(30, "患者端用药建议详情二维码"),
    PATIENT_MEDICATION_ADVICE_LINK(31, "患者端用药建议短信链接"),
    PATIENT_MEDICATION_ADVICE_WEIXIN_SHARE(32, "患者端用药建议微信分享"),
    PATIENT_MEDICATION_ADVICE_LINK_AI(33,"患者端 用药建议/代购处方 短信链接-AI生成"),
    FOLLOWUP_TASK_SMS_LINK_AI(34, "复诊跟踪：AI生成短信链接"),
    FOLLOWUP_REMIND_SMS_LINK_AI(35, "复诊提醒：AI生成短信链接"),
    CURE_RESERVE_CONFIRM_SMS_LINK_AI(36, "复诊日期-未确认：AI生成短信链接"),
    SUPPLEMENT_SMS_LINK_AI(36, "补充诊疗记录：AI生成短信链接"),
    DOCTOR_CONSULT_SMS_LINK(37, "医生接诊"),

    /**
     * 电话咨询相关来源场景
     */
    PATIENT_APPLY_PHONE_CONSULT_RESERVATION_NOTICE(38, "患者提交电话咨询申请"),
    PHONE_CONSULT_RESERVATION_TIME_CONFIRM_NOTICE(39, "电话咨询时间已确认（第一次）"),
    PHONE_CONSULT_RESERVATION_TIME_ADJUST_NOTICE(40, "电话咨询时间已调整"),
    PHONE_CONSULT_RESERVATION_TIME_PATIENT_NOTICE(41, "电话确认时间前5分钟，通知患者"),
    PHONE_CONSULT_RESERVATION_TIME_DOCTOR_NOTICE(42, "电话确认时间前5分钟，通知医生"),

    /**
     * 视频咨询相关来源场景
     */
    PATIENT_APPLY_VIDEO_CONSULT_RESERVATION_NOTICE(43, "患者提交视频咨询申请"),
    VIDEO_CONSULT_RESERVATION_TIME_CONFIRM_NOTICE(44, "视频咨询时间已确认（第一次）"),
    VIDEO_CONSULT_RESERVATION_TIME_ADJUST_NOTICE(45, "视频咨询时间已调整"),
    VIDEO_CONSULT_RESERVATION_TIME_PATIENT_NOTICE(46, "视频咨询时间前5分钟，通知患者"),
    VIDEO_CONSULT_RESERVATION_TIME_DOCTOR_NOTICE(47, "视频咨询时间前5分钟，通知医生"),
    VIDEO_CONSULT_START_NOTICE(48, "视频咨询开始"),

    PAYMENT_BY_OTHERS(3, "他人代付"),
    SELF_REGISTRATION(4, "自主注册"),

    COOPERATIVE_HOSPITAL(5, "合作医院"),

    COOPERATIVE_DEPARTMENT(51, "合作科室"),
    COOPERATIVE_COMMUNITY(52, "合作社区"),
    //弃用，同6
    COOPERATIVE_DOCTOR(53, "医生个人合作"),
    COOPERATIVE_CUSTOMIZE(54, "合作医院自定义"),

    PERSONAL_PUBLIC_ACCOUNT(6, "医生个人公众号"),
    NEWCOMER_INVITATION(7, "BD拉新"),
    WECHAT_VIDEO_NUMBER(8, "微信视频号"),
    PATIENT_RECOMMEND(9, "患者推荐"),
    COVID_19_SOURCE(10, "抗疫专线"),
    ALIPAY_SOURCE(101, "支付宝"),
    TONGLU_SOURCE(11, "桐庐区域就诊码"),
    OPERATIONAL_ACTIVITY(12, "运营活动"),
    HELPER_BIND_DOCTOR_CMS(13, "CMS导入辅助账号医生绑定"),
    PRODUCT_LOGISTICS_QR_CODE(14, "商品物流二维码"),
    ACTIVITY_PROJECT_QR_CODE(15, "项目二维码"),
    /**
     * 职业女性项目的来源,由于前期要写死传参,所以从 120 开始,后期逐步自增,避免和其余来源冲突,其余项目使用时尽量使用 120 往下的数字
     */
    WORKING_WOMEN_SOURCE(120, "(青岛)职业女性项目"),
    FIND_DOCTOR(121, "找医生"),
    RECOMMEND_DOCTOR(122, "推荐医生"),
    ADVANCE_MEDICAL_RECORD_SOURCE(125, "预病历来源"),
    MIND_BODY_SOURCE(123,"心身临观项目"),
    /**
     * 新增 projectCode 和 source的对应关系  后续新增项目时 需要维护该map
     */
    CLIMACTERIC(124,"更年期项目"),
    WORKING_WOMEN_REACH_SOURCE(126,"职业女性-触达项目"),


    /**
     * 后续值的添加，记得查一下配置目前使用到多少，项目的枚举会占用值
     * 建议值尽可能扩大例如200开始
     */
    SCALE_CENTER_ADVANCE_MEDICAL_RECORD_SOURCE(200, "量表测评预病历来源"),

    ;

    private final Integer value;
    private final String description;

    /**
     * 静态 map 初始化
     */
    private static final Map<Long, Integer> PROJECT_ID_SOURCE_MAP = new HashMap<>();

    static {
        PROJECT_ID_SOURCE_MAP.put(ActivityEnum.WORK_WOMEN.getId(), UcUserSourceEnum.WORKING_WOMEN_SOURCE.getValue());
        PROJECT_ID_SOURCE_MAP.put(ActivityEnum.MIND_BODY.getId(), UcUserSourceEnum.MIND_BODY_SOURCE.getValue());
        PROJECT_ID_SOURCE_MAP.put(ActivityEnum.CLIMACTERIC.getId(), UcUserSourceEnum.CLIMACTERIC.getValue());
        PROJECT_ID_SOURCE_MAP.put(ActivityEnum.WORKING_WOMEN_REACH.getId(), UcUserSourceEnum.WORKING_WOMEN_REACH_SOURCE.getValue());
    }

    /**
     * 获取 projectCode 对应的 value（source）
     * @param projectId 项目标识码
     * @return 对应的 value 值，若无匹配则返回 null（或可抛异常/给默认值）
     */
    public static Integer getProjectIdSourceMap(Long projectId) {
        return PROJECT_ID_SOURCE_MAP.get(projectId);
    }

    /**
     * 获取完整的 map
     */
    public static Map<Long, Integer> getAllProjectIdSourceMap() {
        return Collections.unmodifiableMap(PROJECT_ID_SOURCE_MAP);
    }

    UcUserSourceEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static boolean isWomenSource(Integer value) {
        return value.equals(WORKING_WOMEN_SOURCE.value);
    }

    public static boolean isWechatDoctorTeamCode(Integer value) {
        return WECHAT_DOCTOR_TEAM_CODE.value.equals(value);
    }

    public static boolean isJieLuoXuan(Integer value) {
        return JIE_LUO_XUAN.value.equals(value);
    }

    public static boolean isDoctorGongZhongHao(Integer value) {
        return PERSONAL_PUBLIC_ACCOUNT.value.equals(value);
    }

    public static boolean isInvite(Integer value) {
        return NEWCOMER_INVITATION.value.equals(value);
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(UcUserSourceEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(UcUserSourceEnum::getDescription).orElse(StringUtils.EMPTY);
    }


    public static boolean isCooperative(Integer value) {
        return COOPERATIVE_HOSPITAL.value.equals(value) ||
                COOPERATIVE_DEPARTMENT.value.equals(value) ||
                COOPERATIVE_COMMUNITY.value.equals(value) ||
                COOPERATIVE_DOCTOR.value.equals(value) ||
                COOPERATIVE_CUSTOMIZE.value.equals(value) ||
                JIE_LUO_XUAN.value.equals(value) ||
                PAYMENT_BY_OTHERS.value.equals(value) ||
                PERSONAL_PUBLIC_ACCOUNT.value.equals(value) ||
                WECHAT_VIDEO_NUMBER.value.equals(value) ||
                TONGLU_SOURCE.value.equals(value) ||
                PATIENT_RECOMMEND.value.equals(value);
    }


    public static boolean isScan(Integer value) {
        return WECHAT_DOCTOR_CODE.value.equals(value) ||
                WECHAT_BD_DOCTOR_CODE.value.equals(value) ||
                NEWCOMER_INVITATION.value.equals(value) ||
                COVID_19_SOURCE.value.equals(value) ||
                WECHAT_PATIENT_DOCTOR_CODE.value.equals(value);
    }


    public static final String MCN = "MCN机构";
    public static final String DOCTOR_PERSONAL = "医生个人";
    public static final String BD = "BD推荐";
    public static final String PATIENT = "患者推荐";
    public static final String HOSPITAL = "合作医院";
    public static final String DEPARTMENT = "合作科室";
    public static final String COMMUNITY = "合作社区";
    public static final String DOCTOR_ASSISTANT = "健管推荐";
    public static final String TONGLU = "抗疫专线";
    public static final String OPERATIONAL_ACTIVITY_DESC = "运营活动";


    public static String getSourceByValue(Integer value) {
        if (Objects.isNull(value)) {
            return DOCTOR_PERSONAL;
        }

        if (Objects.equals(value, WECHAT_OFFICIAL_ACCOUNT.getValue()) ||
                Objects.equals(value, WECHAT_DOCTOR_CODE.getValue()) ||
                Objects.equals(value, COOPERATIVE_DOCTOR.getValue()) ||
                Objects.equals(value, PERSONAL_PUBLIC_ACCOUNT.getValue())) {
            return DOCTOR_PERSONAL;
        }

        if (Objects.equals(value, JIE_LUO_XUAN.getValue())) {
            return MCN;
        }

        if (Objects.equals(value, WECHAT_BD_DOCTOR_CODE.getValue()) ||
                Objects.equals(value, NEWCOMER_INVITATION.getValue())) {
            return BD;
        }

        if (Objects.equals(value, WECHAT_PATIENT_DOCTOR_CODE.getValue()) ||
                Objects.equals(value, PATIENT_RECOMMEND.getValue())) {
            return PATIENT;
        }

        if (Objects.equals(value, COVID_19_SOURCE.getValue())) {
            return DOCTOR_ASSISTANT;
        }


        if (Objects.equals(value, TONGLU_SOURCE.getValue())) {
            return TONGLU;
        }


        if (Objects.equals(value, COOPERATIVE_HOSPITAL.getValue()) ||
                Objects.equals(value, COOPERATIVE_CUSTOMIZE.getValue())) {
            return HOSPITAL;
        }

        if (Objects.equals(value, COOPERATIVE_DEPARTMENT.getValue())) {
            return DEPARTMENT;
        }

        if (Objects.equals(value, COOPERATIVE_COMMUNITY.getValue())) {
            return COMMUNITY;
        }

        if (Objects.equals(value, OPERATIONAL_ACTIVITY.getValue())) {
            return OPERATIONAL_ACTIVITY_DESC;
        }
        return DOCTOR_PERSONAL;
    }

    public static UcUserSourceEnum getByValue(Integer value) {
        return Arrays.stream(UcUserSourceEnum.values())
                .filter(x -> Objects.equals(value, x.getValue()))
                .findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }


}
