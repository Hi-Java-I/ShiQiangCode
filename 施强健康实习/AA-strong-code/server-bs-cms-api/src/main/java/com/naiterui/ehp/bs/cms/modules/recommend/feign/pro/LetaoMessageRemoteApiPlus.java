package com.naiterui.ehp.bs.cms.modules.recommend.feign.pro;


import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.letao.request.MessageSendBatchRequest;
import com.drstrong.health.third.party.remote.api.letao.LetaoMessageRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;


/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2024/6/13 10:58
 */
@Component
@Slf4j
public class LetaoMessageRemoteApiPlus {

    @Resource
    private LetaoMessageRemoteApi letaoMessageRemoteApi;

    public void sendBatch(MessageSendBatchRequest messageSendBatchRequest) {
        log.info("调用LetaoMessageRemoteApi批量发送消息,param:{}", JSONUtil.toJsonStr(messageSendBatchRequest));
        try {
            Result<String> result = letaoMessageRemoteApi.sendBatch(messageSendBatchRequest);
            if (!result.isSuccess()) {
                log.error("调用LetaoMessageRemoteApi批量发送消息异常,result:{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("调用LetaoMessageRemoteApi批量发送消息异常", e);
        }
    }
}
