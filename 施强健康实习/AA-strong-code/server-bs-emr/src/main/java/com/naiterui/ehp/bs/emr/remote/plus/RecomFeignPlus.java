package com.naiterui.ehp.bs.emr.remote.plus;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.PreWaitBuyAiAgentServiceMqMsg;
import com.naiterui.ehp.bs.emr.remote.IRecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @ClassName RecomFeignPlus
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/27 10:40
 */
@Component
@Slf4j
public class RecomFeignPlus {
    @Resource
    private IRecommendFeignClient recomRemoteFeignClient;

    public void saveAiAgentAndMsgSendCommonService(PreWaitBuyAiAgentServiceMqMsg mqMsg) {
        try {
            log.info("emr服务调用saveAiAgentAndMsgSendCommonService入参,mqMsg:{}", JSONUtil.toJsonStr(mqMsg));
            Result<Void> result = recomRemoteFeignClient.saveAiAgentAndMsgSendCommonService(mqMsg);
            log.info("[emr服务调用失败:saveAiAgentAndMsgSendCommonService],{}", result);
        } catch (Exception e) {
            log.error("[emr服务调用异常:saveAiAgentAndMsgSendCommonService]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
