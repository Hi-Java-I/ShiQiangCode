package com.drstrong.health.message.service.weChat;


import com.drstrong.health.message.model.response.notice.BaseNotice;


/**
 * 订阅消息通知
 *
 * @author gujiadi@cnstrong.cn
 * @date 2021/12/24
 */
public interface ISubscribeNoticeService {
    /**
     * 小程序订阅消息提醒
     */
    void subscribeNotice(BaseNotice param);

}
