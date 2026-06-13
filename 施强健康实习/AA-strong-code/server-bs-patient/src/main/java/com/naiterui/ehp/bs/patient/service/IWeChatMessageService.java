package com.naiterui.ehp.bs.patient.service;

/**
 * @author zhoupeipei
 * @date 2019-06-28 14:30
 * @since 1.0.0
 */
public interface IWeChatMessageService {
    /**
     * 处理微信回调消息
     *
     * @param xmlBody
     *
     * @return
     */
    String handleEventMessage(Integer agencyId, String openId, String xmlBody);
}
