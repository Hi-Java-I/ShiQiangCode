package com.drstrong.health.cure.plus;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.BdAccompanySaveReq;
import com.drstrong.health.cure.feign.IAdAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class AssistantFeignPlus {

    @Resource
    private IAdAssistantFeignClient assistantFeignClient;


    public void confirmVisitDateAddBdAccompany(BdAccompanySaveReq bdAccompanySaveReq) {
        log.info("IAdAssistantFeignClient[]confirmVisitDateAddBdAccompany[]bdAccompanySaveReq:{}", bdAccompanySaveReq);
        try {
            Result<Void> result = assistantFeignClient.confirmVisitDateAddBdAccompany(bdAccompanySaveReq);
            if (result.isSuccess()) {
                log.info("IAdAssistantFeignClient[]confirmVisitDateAddBdAccompany[]result:{}", result);
            } else {
                log.error("IAdAssistantFeignClient[]confirmVisitDateAddBdAccompany[]result:{}", result);
            }
        } catch (Exception e) {
            log.error("调用AssistantFeignClient失败", e);
            throw new BusinessException("调用AssistantFeignClient失败");
        }
    }
}
