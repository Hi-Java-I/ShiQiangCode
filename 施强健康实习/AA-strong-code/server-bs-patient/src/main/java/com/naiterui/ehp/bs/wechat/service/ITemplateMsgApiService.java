package com.naiterui.ehp.bs.wechat.service;

import java.util.Map;

/**
 * @author zhoupeipei
 * @date 2019-06-18 19:53
 * @since 1.0.0
 */
public interface ITemplateMsgApiService {
    /**
     * 跳转指定页面的模板消息
     * @param openId
     * @param templateId
     * @param url
     * @param data
     * @param customColor
     */
    void sendTemplateToUrl(Integer agencyId, String openId, String templateId, String url, Map<String, Object> data, Map<String, String> customColor, String label);


    /**
     * 跳转小程序模板消息
     * @param agencyId
     * @param openId
     * @param templateId
     * @param url
     * @param data
     * @param customColor
     */
    void sendTemplateToMiniProgram(Integer agencyId, String openId, String templateId, String url, Map<String, Object> data, Map<String, String> customColor, String appId, String page, String label);
}
