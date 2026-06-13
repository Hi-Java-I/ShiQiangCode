package com.drstrong.health.cure.plus;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.cure.request.LeTaoNoticeMessageRequest;
import com.drstrong.health.third.party.model.letao.request.MessageLinkDTO;
import com.drstrong.health.third.party.model.letao.request.MessageSendBatchRequest;
import com.drstrong.health.third.party.remote.api.letao.LetaoMessageRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Objects;

/**
 * @author aliangstory
 */
@Slf4j
@Component
public class LeTaoMessageFeignPlus {

    @Resource
    private LetaoMessageRemoteApi letaoMessageRemoteApi;

    /**
     * 批量发送乐桃消息
     * @param messageSendBatchRequest 乐桃消息请求参数
     */
    public Boolean sendBatchLeTaoNotice(MessageSendBatchRequest messageSendBatchRequest){
        try {
            //远程调用发送乐桃消息接口
            log.info("发送乐桃消息开始，请求参数:{}", JsonUtils.toJSONString(messageSendBatchRequest));
            Result<String> responseResult = letaoMessageRemoteApi.sendBatch(messageSendBatchRequest);
            log.info("发送乐桃消息,调用远程接口，返回参数:{}", JsonUtils.toJSONString(responseResult));

            if(Objects.nonNull(responseResult) && responseResult.isSuccess()){
                return Boolean.TRUE;
            }
            return Boolean.FALSE;
        }catch (Exception ex) {
            log.error("发送乐桃消息失败，请求参数:{}, 失败原因:{}", JsonUtils.toJSONString(messageSendBatchRequest), ex.getMessage());
            throw new BusinessException("发送乐桃消息失败，出现异常");
        }
    }
}
