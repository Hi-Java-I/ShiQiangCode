package com.naiterui.ehp.bs.patient.service.message.wechat;


import com.drstrong.health.common.mq.wechat.CustomMessageDTO;
import com.drstrong.health.common.mq.wechat.TextMessageDTO;
import com.naiterui.ehp.bs.patient.bo.notice.BaseNotice;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/7/21 17:19
 */
public interface IWeChatSendMessageService {
    String sendMiniPageCustomMessage(CustomMessageDTO customMessageDTO, Integer agencyId);

    String sendTextCustomMessage(TextMessageDTO textMessageDTO, Integer agencyId);

    void miniTemplate(BaseNotice param, Integer agencyId);
}
