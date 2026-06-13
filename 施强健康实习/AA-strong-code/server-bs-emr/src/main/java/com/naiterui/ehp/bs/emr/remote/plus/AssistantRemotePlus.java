package com.naiterui.ehp.bs.emr.remote.plus;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.BdAccompanySaveReq;
import com.naiterui.ehp.bs.emr.remote.AssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class AssistantRemotePlus {

    @Resource
    private AssistantFeignClient assistantFeignClient;

    public void confirmVisitDateAddBdAccompany(BdAccompanySaveReq bdAccompanySaveReq) {
        log.info("AssistantRemotePlus[]confirmVisitDateAddBdAccompany[]bdAccompanySaveReq:{}", bdAccompanySaveReq);
        try {
            Result<Void> result = assistantFeignClient.confirmVisitDateAddBdAccompany(bdAccompanySaveReq);
            if (result.isSuccess()) {
                log.info("AssistantRemotePlus[]confirmVisitDateAddBdAccompany[]result:{}", result);
            } else {
                log.error("AssistantRemotePlus[]confirmVisitDateAddBdAccompany[]result:{}", result);
            }
        } catch (Exception e) {
            log.error("调用AssistantFeignClient失败", e);
            throw new BusinessException("调用AssistantFeignClient失败");
        }
    }

}
