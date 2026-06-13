package com.naiterui.ehp.bs.patient.service;

import com.naiterui.ehp.bs.patient.bo.notice.BaseNotice;

/**
 * 模板消息通知
 * @author zhoupeipei
 * @date 2019-06-19 15:06
 * @since 1.0.0
 */
public interface ITemplateNoticeService {
    /**
     * 系统通知-模板提醒
     * @param param
     */
    void notice(Integer agencyId, BaseNotice param);


    /**
     * 小程序模板消息
     * @param agencyId
     * @param param
     */
    void miniTemplate(Integer agencyId, BaseNotice param, String appId, String page);
}
