package com.drstrong.health.message.ai.constant;

/**
 * @author lx
 * @date 2023/2/2 10:40
 */
public class AIConstants {

    /**
     * 限制用户频繁访问
     */
    public static final String AI_USE_REDIS_KEY = "AI:USE:%s";

    /**
     * 限制用户频繁访问
     */
    public static final String AI_USE_REDIS_VALUE = "1";

    public static final String AI_DATA_NAME = "data";

    public static final String QUESTION_ANSWER_V3 = "question_answer_v3";

    public static final String HEALTH_QUESTION_CLASSIFY = "health_question_classify";


    /**
     * 专业且通俗易懂风格
     */
    public static final Integer AI_STYLE_COMMON_MAJOR = 0;

    /**
     * 专业风格
     */
    public static final Integer AI_STYLE_MAJOR = 1;

    /**
     * 通俗风格
     */
    public static final Integer AI_STYLE_POPULAR = 2;


    /**
     * 引用AI内容
     */
    public static final Integer AI_MSG_QUOTE = 1;

    /**
     * 未引用AI内容
     */
    public static final Integer AI_MSG_NOT_QUOTE = 0;

    /**
     * 新版AI默认类型
     */
    public static final Integer NEW_DEFAULT_AI_VERSION_TYPE = 1;

    /**
     * 新增患者信息版本AI
     */
    public static final Integer ADD_PATIENT_INFO_AI_VERSION_TYPE = 2;

}
