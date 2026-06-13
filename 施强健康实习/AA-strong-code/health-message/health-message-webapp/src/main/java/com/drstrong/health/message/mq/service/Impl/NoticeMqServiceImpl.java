package com.drstrong.health.message.mq.service.Impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.drstrong.health.message.mq.service.NoticeMqService;
import com.drstrong.health.message.service.notice.INoticeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author zws
 * 医生消息通知
 */
@Service
@Slf4j
public class NoticeMqServiceImpl implements NoticeMqService {

    @Autowired
    private INoticeService noticeService;

    @Override
    public void doctorNoticeSend(BaseMessage baseMessage) {
        try {
            log.info("[消息通知推送存储]-通知存储监听器收到一条消息，message:{}", baseMessage);
            if (null != baseMessage && CharSequenceUtil.isNotEmpty(baseMessage.getContent())) {
                NoticePushMqRequest noticePushMqRequest = JSON.parseObject(baseMessage.getContent(), NoticePushMqRequest.class);
                noticeService.doctorNoticeSend(noticePushMqRequest);
            } else {
                log.warn("[消息通知推送存储]-通知存储监听器参数错误，message:{}", baseMessage);
            }
        } catch (Exception e) {
            log.error("[消息通知推送存储]-通知存储监听器错误，message:{}", baseMessage, e);
        }
    }
}
