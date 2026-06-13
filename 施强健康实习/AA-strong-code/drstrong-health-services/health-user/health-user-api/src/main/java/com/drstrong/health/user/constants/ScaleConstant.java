package com.drstrong.health.user.constants;


public class ScaleConstant {

    /**
     * 量表结果是否焦虑字段
     */
    public static final String HAS_ANXIETY = "hasAnxiety";

    /**
     * 量表结果是否更年期字段
     */
    public static final String HAS_MENOPAUSE = "hasMenopause";

    /**
     * 量表结果是否抑郁症字段
     */
    public static final String HAS_DEPRESSION = "hasDepression";

    /**
     * 量表结果是否睡眠问题字段
     */
    public static final String HAS_SLEEP_ISSUES = "hasSleepIssues";

    /**
     * 量表结果是否月经问题字段
     */
    public static final String HAS_MENSTRUAL_ISSUES = "hasMenstrualIssues";

    /**
     * 量表结果是否妇科问题字段
     */
    public static final String HAS_GYNECOLOGICAL_ISSUES = "hasGynecologicalIssues";

    /**
     * 量表问题结果
     */
    public static final String ISSUES_RESULT = "1";

    /**
     * 非健康人群,知乐领取文案
     */
    public static final String NO_HEALTH_CROWD_COPYWRITING = "知乐胶囊，改善心情和睡眠，守护职业女性身心健康，点击了解更多~";

    /**
     * 健康人群，知乐领取文案
     */
    public static final String HEALTH_CROWD_COPYWRITING = "您符合知乐胶囊免费试用条件。名额优先，先到先得。点击速领试用装~";

    /**
     * 按钮状态，立即领取
     */
    public static final Integer BUTTON_STATUS_GET_IT_NOW = 1;

    /**
     * 按钮状态，了解更多
     */
    public static final Integer BUTTON_STATUS_LEARN_MORE = 2;

    /**
     * 量表填写结果url
     */
    @Deprecated
    public static final String SCALE_RESULT_URL = "https://letao.cnstrong.cn/survey-center-mobile/#/survey?surveyId=%s&mode=readPretty&resultId=%s&userId=203004";

    /**
     * 可能存在问题文案
     */
    public static final String THERE_MAY_BE_ISSUES_COPYWRITING = "%s可能存在%s问题。以上问题，请您及时咨询医生。";

    /**
     * 可能存在问题文案（女性协会、触达）
     */
    public static final String WOMEN_THERE_MAY_BE_ISSUES_COPYWRITING = "%s可能存在%s问题。";

    /**
     * 情绪问题提示语
     */
    public static final String EMOTIONAL_PROBLEM_HEALTH_PROMPT = "您好，根据问卷结果，您在睡眠和情绪方面似乎有些困扰。为了能让医生更全面地帮您解决问题，方便跟我讲讲具体情况吗？";

    /**
     * 生殖问题提示语
     */
    public static final String REPRODUCTIVE_HEALTH_PROMPT = "您好，根据问卷结果，您在生殖健康方面似乎有些困扰。为了能让医生更全面地帮您解决问题，方便跟我讲讲具体情况吗？";

    /**
     * 系统推荐医生
     */
    public static final Integer SYSTEM_RECOMMEND_DOCTOR = 1;

    /**
     * 患者找医生
     */
    public static final Integer PATIENT_FIND_DOCTOR = 2;

    /**
     * 量表填写锁
     */
    public static final String SCALE_FILL_LOCK = "SCALE:FILL:LOCK:%s";

}
