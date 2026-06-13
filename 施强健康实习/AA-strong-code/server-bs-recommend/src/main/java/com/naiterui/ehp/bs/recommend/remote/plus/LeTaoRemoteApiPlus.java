package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.common.base.Result;
import cn.strong.letao.msg.center.remote.api.MsgProducerRemoteApi;
import cn.strong.letao.msg.center.remote.api.model.producer.ProducerSendBatchDirectRequest;
import com.drstrong.health.third.party.model.letao.request.MessageSendBatchRequest;
import com.drstrong.health.third.party.remote.api.letao.LetaoMessageRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;


@Component
@Slf4j
public class LeTaoRemoteApiPlus {

    @Resource
    private MsgProducerRemoteApi msgProducerRemoteApi;

    @Resource
    private LetaoMessageRemoteApi letaoMessageRemoteApi;

    public void sendReportFormsMsg(ProducerSendBatchDirectRequest param) {
        log.info("调用乐桃远程接口推送消息,param:{}", JSONUtil.toJsonStr(param));
        try {
            Result<String> result = msgProducerRemoteApi.sendBatch(param);
            if (ObjectUtil.isNull(result) || !result.getSuccess()) {
                log.error("调用乐桃推送消息失败,result:{}", JSONUtil.toJsonStr(result));
                return;
            }
            log.info("乐桃消息成功,result:{}", JSONUtil.toJsonStr(result));
        } catch (Exception e) {
            log.error("调用乐桃推送消息异常", e);
        }
    }

    public String sendBatch(MessageSendBatchRequest messageSendBatchRequest) {
        log.info("调用LetaoMessageRemoteApi批量发送消息,param:{}", JSONUtil.toJsonStr(messageSendBatchRequest));
        try {
            com.drstrong.health.common.model.Result<String> result = letaoMessageRemoteApi.sendBatch(messageSendBatchRequest);
            if (!result.isSuccess()) {
                log.error("调用LetaoMessageRemoteApi批量发送消息异常,result:{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("调用LetaoMessageRemoteApi批量发送消息异常", e);
        }
        return StrUtil.EMPTY;
    }
}
