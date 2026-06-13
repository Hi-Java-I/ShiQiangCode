package com.naiterui.ehp.bs.recommend.remote.plus;


import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.BdAccompanyQueryReq;
import com.drstrong.health.common.request.bd.BdAccompanySaveReq;
import com.drstrong.health.common.request.bd.BdAccompanyUpdateReq;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;
import com.drstrong.health.user.vo.BsUserDoctorVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.remote.IAdAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.util.List;

@Component
@Slf4j
public class AssistantFeignPlus {

    @Resource
    private IAdAssistantFeignClient adAssistantFeignClient;

    public BdAccompanyQueryRes queryBdAccompanyById(Long id) {
        try {
            log.info("根据id获取陪诊记录详情，id：{}", id);
            Result<BdAccompanyQueryRes> result = adAssistantFeignClient.queryBdAccompanyById(id);
            if (null != result && Boolean.TRUE.equals(result.isSuccess())) {
                return result.getData();
            } else {
                log.error("根据id获取陪诊记录详情，id：{}，result：{}", id, result);
            }
        } catch (Exception e) {
            log.error("根据id获取陪诊记录详情失败", e);
        }
        return null;
    }

    public BdAccompanyQueryRes queryBdAccompanyByIdV2(Long id) {
        try {
            Result<BdAccompanyQueryRes> result = adAssistantFeignClient.queryBdAccompanyByIdV2(id);
            if (null != result && Boolean.TRUE.equals(result.isSuccess())) {
                return result.getData();
            } else {
                log.error("根据id获取陪诊记录详情V2，id：{}，result：{}", id, result);
            }
        } catch (Exception e) {
            log.error("根据id获取陪诊记录详情失败V2", e);
        }
        return null;
    }

    public List<BdAccompanyQueryRes> queryBdAccompanyByIds(List<Long> ids) {
        try {
            Result<List<BdAccompanyQueryRes>> result = adAssistantFeignClient.queryBdAccompanyByIds(ids);
            if (null != result && Boolean.TRUE.equals(result.isSuccess())) {
                return result.getData();
            } else {
                log.error("根据id获取陪诊记录详情，ids：{}，result：{}", ids, result);
            }
        } catch (Exception e) {
            log.error("根据id获取陪诊记录详情失败", e);
        }
        return null;
    }

    public void updateBdAccompany(BdAccompanyUpdateReq req) {
        log.info("更新陪诊记录详情，req：{}", req);
        try {
            Result<Void> result = adAssistantFeignClient.updateBdAccompany(req);
            if (null != result && Boolean.TRUE.equals(result.isSuccess())) {
                return;
            } else {
                log.error("更新陪诊记录详情，req：{}，result：{}", req, result);
            }
        } catch (Exception e) {
            log.error("更新陪诊记录详情失败", e);
        }
    }

    public void confirmVisitDateAddBdAccompany(BdAccompanySaveReq bdAccompanySaveReq) {
        log.info("IAdAssistantFeignClient[]confirmVisitDateAddBdAccompany[]bdAccompanySaveReq:{}", bdAccompanySaveReq);
        try {
            Result<Void> result = adAssistantFeignClient.confirmVisitDateAddBdAccompany(bdAccompanySaveReq);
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

    public void patientReceiveUpdateAccompany(PatientCommonHandleReq req) {
        log.info("IAdAssistantFeignClient[]patientReceiveUpdateAccompany[]req:{}", req);
        try {
            Result<Void> result = adAssistantFeignClient.patientReceiveUpdateAccompany(req);
            if (result.isSuccess()) {
                log.info("IAdAssistantFeignClient[]patientReceiveUpdateAccompany[]result:{}", result);
            } else {
                log.error("IAdAssistantFeignClient[]patientReceiveUpdateAccompany[]result:{}", result);
            }
        } catch (Exception e) {
            log.error("调用AssistantFeignClient失败", e);
        }
    }

    public BdAccompanyQueryRes getBdAccompanyByPrescriptionSn(String prescriptionSn) {
        log.info("IAdAssistantFeignClient[]getBdAccompanyByPrescriptionSn[]prescriptionSn:{}", prescriptionSn);
        try {
            Result<BdAccompanyQueryRes> result = adAssistantFeignClient.getBdAccompanyByPrescriptionSn(prescriptionSn);
            if (result.isSuccess()) {
                log.info("IAdAssistantFeignClient[]getBdAccompanyByPrescriptionSn[]result:{}", result);
                return result.getData();
            } else {
                log.error("IAdAssistantFeignClient[]getBdAccompanyByPrescriptionSn[]result:{}", result);
            }
        } catch (Exception e) {
            log.error("调用AssistantFeignClient失败", e);
        }
        return null;
    }

    public List<BdAccompanyQueryRes> queryList(BdAccompanyQueryReq req) {
        log.info("IAdAssistantFeignClient[]getBdAccompanyByPrescriptionSn[]prescriptionSn:{}", req);
        try {
            Result<List<BdAccompanyQueryRes>> result = adAssistantFeignClient.queryList(req);
            if (result.isSuccess()) {
                log.info("IAdAssistantFeignClient[]queryList[]result:{}", result);
                return result.getData();
            } else {
                log.error("IAdAssistantFeignClient[]queryList[]result:{}", result);
            }
        } catch (Exception e) {
            log.error("调用AssistantFeignClient失败", e);
        }
        return Lists.newArrayList();
    }

    public List<BsUserDoctorVO> queryBDBindDoctor(Long bdUcId) {
        log.info("IAdAssistantFeignClient[]queryBDBindDoctor[]bdUcId:{}", bdUcId);
        try {
            Result<List<BsUserDoctorVO>> result = adAssistantFeignClient.queryBDBindDoctor(bdUcId);
            if (result.isSuccess()) {
                log.info("IAdAssistantFeignClient[]queryBDBindDoctor[]result:{}", result);
                return result.getData();
            } else {
                log.error("IAdAssistantFeignClient[]queryBDBindDoctor[]result:{}", result);
            }
        } catch (Exception e) {
            log.error("调用AssistantFeignClient失败", e);
            return Lists.newArrayList();
        }
        return Lists.newArrayList();
    }
}
