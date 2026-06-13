package com.drstrong.health.common.utils;

import lombok.extern.slf4j.Slf4j;

/**
 * @author 计划/问卷工具类
 */
@Slf4j
public class SurveyUtils {

    private static final String URL_KEY_PREVIEW = "quesPrvw";
    private static final String URL_KEY_ANSWERED = "quesAnsr";
    private static final String URL_KEY_QUESTION_LIST = "quesList";

    /**
     * 拼接已填写或已提交的url
     * 【未发送、已发送】：https://patienttest.drstrong.cn/vue/dist/#/quesPrvw/11
     * 【已提交、已指导】：https://patienttest.drstrong.cn/vue/dist/#/quesAnsr/11/547
     */
    public static String surveySendAnsweredUrl(Long surveySendId, Long surveyId, String surveyUrl) {
        int priviewUrlKeyworkIndex = surveyUrl.lastIndexOf(URL_KEY_PREVIEW);
        if (priviewUrlKeyworkIndex > 0) {
            String surveyUrlPrefix = surveyUrl.substring(0, priviewUrlKeyworkIndex);
            StringBuilder surveySendUrl = new StringBuilder(surveyUrlPrefix);
            surveySendUrl.append(URL_KEY_ANSWERED).append("/").append(surveyId).append("/").append(surveySendId);
            return surveySendUrl.toString();
        } else {
            log.error("随访: surveySendAnsweredUrl解析失败：{}", surveyUrl);
            return surveyUrl;
        }
    }


    /**
     * 拼接患者填写的url
     * https://patienttest.drstrong.cn/vue/dist/#/quesList/11/547
     */
    public static String surveySendQuestionListUrl(Long surveySendId, Long surveyId, String surveyUrl) {
        int priviewUrlKeyworkIndex = surveyUrl.lastIndexOf(URL_KEY_PREVIEW);
        if (priviewUrlKeyworkIndex > 0) {
            String surveyUrlPrefix = surveyUrl.substring(0, priviewUrlKeyworkIndex);
            StringBuilder surveySendUrl = new StringBuilder(surveyUrlPrefix);
            surveySendUrl.append(URL_KEY_QUESTION_LIST).append("/").append(surveyId).append("/").append(surveySendId);
            return surveySendUrl.toString();
        } else {
            log.error("随访: surveySendQuestionListUrl解析失败：{}", surveyUrl);
            return surveyUrl;
        }
    }

    /**
     * 拼接量表中心结果URL
     * 116 4540
     * 【未发送，已发送】：https://infratest4.drstrong.cn/survey-center-mobile/#/questionnaire?surveyId={surveyId}&mode=readOnly
     * 【已发送，已填写】：https://infratest4.drstrong.cn/survey-center-mobile/#/questionnaire?surveyId={surveyId}&resultId={resultId}&mode=readPretty
     */
    public static String scaleCenterAnswerUrl(Long surveyId, Long resultId, String surveyUrl) {
        // 解析基础URL部分，移除原有的查询参数
        int queryIndex = surveyUrl.indexOf('?');
        String baseUrl;
        if (queryIndex > 0) {
            baseUrl = surveyUrl.substring(0, queryIndex);
        } else {
            baseUrl = surveyUrl;
        }

        // 构建新的URL，添加resultId和mode=readPretty参数
        StringBuilder newUrl = new StringBuilder(baseUrl);
        newUrl.append("?surveyId=").append(surveyId)
                .append("&resultId=").append(resultId);
        return newUrl.toString();
    }
}
