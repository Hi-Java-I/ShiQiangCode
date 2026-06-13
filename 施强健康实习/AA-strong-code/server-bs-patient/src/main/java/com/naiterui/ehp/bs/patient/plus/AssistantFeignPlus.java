package com.naiterui.ehp.bs.patient.plus;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.BdAccompanyUpdateReq;
import com.naiterui.ehp.bs.patient.feign.AssistantFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author liuyi
 */
@Component
@Slf4j
public class AssistantFeignPlus {
    @Resource
    private AssistantFeign assistantFeign;


    public void updateAccompanyPatientScanStatus(BdAccompanyUpdateReq bdAccompanyUpdateReq) {
        log.info("updateAccompanyPatientScanStatus bdAccompanyUpdateReq:{}",  bdAccompanyUpdateReq);
        try {
            Result<Void> result = assistantFeign.updateAccompanyPatientScanStatus(bdAccompanyUpdateReq);
            if (null == result || !result.isSuccess()) {
                log.error("更新患者扫码绑定失败 bdAccompanyUpdateReq:{} result:{}", bdAccompanyUpdateReq, result);
            }
        } catch (Exception e) {
            log.error("更新患者扫码绑定失败 bdAccompanyUpdateReq:{}", bdAccompanyUpdateReq, e);
        }
    }
}
