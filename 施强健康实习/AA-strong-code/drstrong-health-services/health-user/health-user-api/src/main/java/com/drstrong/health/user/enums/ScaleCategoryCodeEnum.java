package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/9/17 14:44
 * @ClassName: ScaleCategoryCodeEnum
 * @Description : 量表分类编码枚举
 */
@AllArgsConstructor
@Getter
public enum ScaleCategoryCodeEnum {

    /**
     * 量表分类编码
     */

    ALL_TOPIC("ALL_TOPIC", "全部", "TOPIC"),

    PSYCHOLOGY("PSYCHOLOGY", "心理", "TOPIC"),

    PAIN("PAIN", "疼痛", "TOPIC"),

    MALE_GENDER("MALE_GENDER", "男性", "TOPIC"),

    FEMALE_GENDER("FEMALE_GENDER", "女性", "TOPIC"),

    COMPREHENSIVE("COMPREHENSIVE", "综合", "TOPIC"),

    INITIAL("INITIAL", "初次弹窗引导测评", "MODEL"),

    POPULAR("POPULAR", "大家都在测", "MODEL"),

    SELECT("SELECT", "为你精选", "MODEL"),

    TOPIC("TOPIC", "主题分类", "MODEL"),

    DEPRESSION_ASSESSMENT("DEPRESSION_ASSESSMENT", "抑郁测评", "SECTION"),

    ANXIETY_ASSESSMENT("ANXIETY_ASSESSMENT", "焦虑测试", "SECTION"),

    STRESS_ASSESSMENT("STRESS_ASSESSMENT", "压力测试", "SECTION"),

    ;

    private final String code;

    private final String desc;

    /**
     * 业务分类
     */
    private final String businessType;

}
