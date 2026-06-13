package com.drstrong.health.order.remote.outer.plus;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;
import com.drstrong.health.order.feign.IAdAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Component
@Slf4j
public class AdAssistantPlus {

    @Resource
    private IAdAssistantFeignClient adAssistantFeignClient;

    public BdAccompanyQueryRes getAccompanyRecordInfoByUcPatientId(@RequestParam(value = "ucPatientId") Long ucPatientId){
        log.info("invoke AdAssistantPlus.getAccompanyRecordInfoByUcPatientId() param:{}", ucPatientId);
        try  {
            Result<BdAccompanyQueryRes> result = adAssistantFeignClient.getAccompanyRecordInfoByUcPatientId(ucPatientId);
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
            return null;
        } catch (Exception e) {
            log.error("invoke AdAssistantPlus.getAccompanyRecordInfoByUcPatientId() an exception occurred !!!", e);
            return null;
        }
    }

    public void updateBdAccompanyExtInfoSyncStatusByIds(List<Long> ids) {
        log.info("updateBdAccompanyExtInfoSyncStatusByIds:{}", JSONObject.toJSONString(ids));
        try {
            Result<Void> result = adAssistantFeignClient.updateBdAccompanyExtInfoSyncStatusByIds(ids);
            if (!result.isSuccess()) {
                log.error("updateBdAccompanyExtInfoSyncStatusByIds 更新扩展信息同步状态失败:{}", JSONObject.toJSONString(ids));
            }
        } catch (Exception e) {
            log.error("updateBdAccompanyExtInfoSyncStatusByIds 更新扩展信息同步状态失败:", e);
        }
    }

    public BdAccompanyQueryRes getBdAccompanyByPrescriptionSn(String prescriptionSn){
        log.info("invoke AdAssistantPlus.getBdAccompanyByPrescriptionSn() param:{}", prescriptionSn);
        try  {
            Result<BdAccompanyQueryRes> result = adAssistantFeignClient.getBdAccompanyByPrescriptionSn(prescriptionSn);
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
            return null;
        } catch (Exception e) {
            log.error("invoke AdAssistantPlus.getBdAccompanyByPrescriptionSn() an exception occurred !!!", e);
            return null;
       }
    }
}
