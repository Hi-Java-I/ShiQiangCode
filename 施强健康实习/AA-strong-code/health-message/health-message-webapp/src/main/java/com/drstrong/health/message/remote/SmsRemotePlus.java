package com.drstrong.health.message.remote;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.sms.MessageResponseVO;
import com.drstrong.health.common.vo.sms.SendInfoParamVO;
import com.drstrong.health.message.fegin.ISmsFeignClient;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Optional;

@Component
@Slf4j
public class SmsRemotePlus {

    @Resource
    private ISmsFeignClient smsFeignClient;

    public MessageResponseVO sendSms(SendInfoParamVO sendInfoParamVO) {
        log.info("[发送短信]--入参:{}", sendInfoParamVO);
        MessageResponseVO messageResponseVO = new MessageResponseVO();
        try {
            Result<MessageResponseVO> result = smsFeignClient.sendSms(sendInfoParamVO);
            messageResponseVO = Optional.ofNullable(result)
                    .map(Result::getData)
                    .orElse(null);
            log.info("[发送短信]--发送短信出参:{}", messageResponseVO);
            return messageResponseVO;
        } catch (Exception e) {
            log.error("[发送短信]--发送短信失败参数：{}", sendInfoParamVO, e);
            return messageResponseVO;
        }
    }
}
