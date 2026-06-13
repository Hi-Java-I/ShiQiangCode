package com.drstrong.health.message.service.notice;


import com.drstrong.health.message.mq.request.NoticePushMqRequest;

/**
 * @author zws
 * 医生端消息通知
 */
public interface INoticeService {

    /**
     * 存储消息通知
     */
    Long doctorNoticeSend(NoticePushMqRequest noticePushDTO);
}
