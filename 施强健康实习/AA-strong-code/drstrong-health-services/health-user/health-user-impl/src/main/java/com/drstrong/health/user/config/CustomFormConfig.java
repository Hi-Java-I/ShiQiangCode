package com.drstrong.health.user.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * 动态表单相关配置
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:12 2025/3/13
 * @description ：动态表单相关配置
 */
@RefreshScope
@Data
@Configuration
public class CustomFormConfig {

    /**
     *  动态表单预览地址
     */
    @Value("${custom.form.readonly.url:https://letao.cnstrong.cn/survey-center-mobile/#/questionnaire?surveyId=%s&mode=readOnly }")
    private String customFormReadonlyUrl;
    /**
     *  动态表单填写地址
     */
    @Value("${custom.form.fill.url:https://letao.cnstrong.cn/survey-center-mobile/#/questionnaire?surveyId=%s&resultId=%s}")
    private String customFormFillUrl;

    /**
     * 动态表单填写结果地址
     */
    @Value("${custom.form.fill.result.url:https://letao.cnstrong.cn/survey-center-mobile/#/answer?surveyId=%s&resultId=%s}")
    private String customFormFillResultUrl;

    /**
     * 动态表单填写详情地址
     */
    @Value("${custom.form.fill.detail.url:https://letao.cnstrong.cn/survey-center-mobile/#/questionnaire?surveyId=%s&mode=readPretty&resultId=%s}")
    private String customFormFillDetailUrl;

    /**
     * 量表测评量表填写详情地址
     */
    @Value("${scale.center.application.custom.form.fill.detail.url:https://letao.cnstrong.cn/survey-center-mobile/#/survey?surveyId=%s}")
    private String scaleCenterApplicationCustomFormFillDetailUrl;
}
