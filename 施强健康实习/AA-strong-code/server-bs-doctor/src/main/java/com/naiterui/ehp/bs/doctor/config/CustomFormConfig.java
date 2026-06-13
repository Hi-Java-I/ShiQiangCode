package com.naiterui.ehp.bs.doctor.config;

import com.ctrip.framework.apollo.spring.annotation.ApolloJsonValue;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

import java.util.List;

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
     * 兼容新老版本动态表单（量表中心）
     */
    @Value("${doctor.health.scale.center.setting:false}")
    private Boolean doctorHealthScaleCenterSetting;

    /**
     * 医生端——量表列表，量表黑名单
     */
    @ApolloJsonValue("${health.scale.center.doctor.survey.black.list:[]}")
    private List<Long> doctorSurveyBlackList;
}
