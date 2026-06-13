package com.drstrong.health.user.remote;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.*;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.user.dto.request.OldOrNewPatientRequest;
import com.drstrong.health.user.feign.AssistantFeign;
import com.drstrong.health.user.vo.DiagnosisGroupVO;
import com.drstrong.health.user.vo.OldOrNewPatientVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

/**
 * @author liuyi
 */
@Component
@Slf4j
public class AssistantRemotePlus {
    @Resource
    private AssistantFeign assistantFeign;

    public BdAccompanyQueryRes findBdAccompanyOneByPhone(BdAccompanyQueryReq bdAccompanyQueryReq) {
        log.info("findBdAccompanyListByPhone 入参:{}", JSONObject.toJSONString(bdAccompanyQueryReq));
        BdAccompanyQueryRes bdAccompanyQueryRes;
        try {
            Result<BdAccompanyQueryRes> one = assistantFeign.findBdAccompanyOneByPhone(bdAccompanyQueryReq);
            bdAccompanyQueryRes = Optional.ofNullable(one).map(Result::getData).orElse(null);
            log.info("findBdAccompanyListByPhone 出参:{}", JSONObject.toJSONString(bdAccompanyQueryRes));
        } catch (Exception e) {
            log.error("findBdAccompanyListByPhone:", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return bdAccompanyQueryRes;
    }

    public void scanAddBdAccompany(BdAccompanySaveReq req) {
        log.info("addBdAccompany 入参:{}", JSONObject.toJSONString(req));
        try {
            Result<Void> result = assistantFeign.scanAddBdAccompany(req);
            log.info("addBdAccompany 出参:{}", JSONObject.toJSONString(result));
            if (!result.isSuccess()) {
                throw new BusinessException(ResultStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("addBdAccompany:", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void updateBdAccompany(BdAccompanyUpdateReq bdAccompanyUpdateReq) {
        log.info("updateBdAccompany:{}", JSONObject.toJSONString(bdAccompanyUpdateReq));
        try {
            Result<Void> result = assistantFeign.updateBdAccompany(bdAccompanyUpdateReq);
            if (!result.isSuccess()) {
                throw new BusinessException(ResultStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("updateBdAccompany:", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void syncRemark(BdUserRemarkUpdateRequest synergyRemark) {
        log.info("updateRemark:{}", JSONObject.toJSONString(synergyRemark));
        try {
            Result<Void> result = assistantFeign.syncRemark(synergyRemark);
            if (!result.isSuccess()) {
                throw new BusinessException(ResultStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("updateRemark:", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void updateBdAccompanyExtInfoSyncStatusByIds(List<Long> ids) {
        log.info("updateBdAccompanyExtInfoSyncStatusByIds:{}", JSONObject.toJSONString(ids));
        try {
            Result<Void> result = assistantFeign.updateBdAccompanyExtInfoSyncStatusByIds(ids);
            if (!result.isSuccess()) {
                throw new BusinessException(ResultStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("updateBdAccompanyExtInfoSyncStatusByIds:", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public BdAccompanyQueryRes getBdAccompanyByPrescriptionSn(String prescriptionSn) {
        log.info("getBdAccompanyByPrescriptionSn 入参:{}", prescriptionSn);
        if (StrUtil.isBlank(prescriptionSn)) {
            return null;
        }
        try {
            Result<BdAccompanyQueryRes> result = assistantFeign.getBdAccompanyByPrescriptionSn(prescriptionSn);
            log.info("getBdAccompanyByPrescriptionSn 返回:{}", JSONObject.toJSONString(result));
            if (result.isSuccess()) {
                return Optional.ofNullable(result).map(Result::getData).orElse(null);
            }
        } catch (Exception e) {
            log.error("getBdAccompanyByPrescriptionSn:", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    public Result<Void> patientReceiveUpdateAccompany(PatientCommonHandleReq req) {
        log.info("patientReceiveUpdateAccompany:{}", JSONObject.toJSONString(req));
        try {
            Result<Void> result = assistantFeign.patientReceiveUpdateAccompany(req);
            log.info("patientReceiveUpdateAccompany:{}", JSONObject.toJSONString(result));
            return Result.success();
        } catch (Exception e) {
            log.error("patientReceiveUpdateAccompany:", e);
            return Result.failed(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<BdAccompanyQueryRes> queryAccompanyInfo(BdAccompanyQueryReq req) {
        log.info("queryAccompanyInfo 入参:{}", JSONObject.toJSONString(req));
        try {
            Result<List<BdAccompanyQueryRes>> result = assistantFeign.queryAccompanyInfo(req);
            log.info("queryAccompanyInfo 出参:{}", JSONObject.toJSONString(result));
            return Optional.ofNullable(result).map(Result::getData).orElse(Lists.newArrayList());
        } catch (Exception e) {
            log.error("queryAccompanyInfo 报错:", e);
            return Lists.newArrayList();
        }
    }

    public void deleteAccompanyByIds(List<Long> ids){
        log.info("deleteAccompanyByIds 入参:{}", JSONObject.toJSONString(ids));
        try {
            Result<Void> result = assistantFeign.deleteAccompanyByIds(ids);
            log.info("deleteAccompanyByIds 出参:{}", JSONObject.toJSONString(result));
        } catch (Exception e) {
            log.error("deleteAccompanyByIds 报错:", e);
        }
    }

    public OldOrNewPatientVO getPatientInfoByPhone(OldOrNewPatientRequest req){
        log.info("getPatientInfoByPhone 入参:{}", JSONObject.toJSONString(req));
        try {
            Result<OldOrNewPatientVO> result = assistantFeign.getPatientInfoByPhone(req);
            log.info("getPatientInfoByPhone 出参:{}", JSONObject.toJSONString(result));
            return Optional.ofNullable(result).map(Result::getData).orElse(null);
        } catch (Exception e) {
            log.error("getPatientInfoByPhone 报错:", e);
            return null;
        }
    }

    public void updatePhone(BdAccompanyUpdateReq req) {
        log.info("updatePhone 入参:{}", JSONObject.toJSONString(req));
        try {
            Result<Void> result = assistantFeign.updatePhone(req);
            log.info("updatePhone 出参:{}", JSONObject.toJSONString(result));
        } catch (Exception e) {
            log.error("updatePhone 报错:", e);
        }
    }

    public List<DiagnosisGroupVO> getDiagnosisGroup(String projectCode) {
        log.info("getDiagnosisGroup 入参:{}", JSONObject.toJSONString(projectCode));
        try {
            Result<List<DiagnosisGroupVO>> result = assistantFeign.getDiagnosisGroup(projectCode);
            log.info("getDiagnosisGroup 出参:{}", JSONObject.toJSONString(result));
            return Optional.ofNullable(result).map(Result::getData).orElse(Lists.newArrayList());
        } catch (Exception e) {
            log.error("getDiagnosisGroup 报错:", e);
            return Lists.newArrayList();
        }
    }

    public List<DiagnosisVO> getDiagnosisByDiagnosisGroupCode(String diagnosisGroupCode){
        log.info("getDiagnosisByDiagnosisGroupCode 入参:{}", diagnosisGroupCode);
        if (StrUtil.isBlank(diagnosisGroupCode)){
            return Lists.newArrayList();
        }
        try {
            Result<List<DiagnosisVO>> result = assistantFeign.getDiagnosisByDiagnosisGroupCode(diagnosisGroupCode);
            log.info("getDiagnosisByDiagnosisGroupCode 出参:{}", JSONObject.toJSONString(result));
            return Optional.ofNullable(result).map(Result::getData).orElse(Lists.newArrayList());
        } catch (Exception e) {
            log.error("getDiagnosisByDiagnosisGroupCode 报错:", e);
            return Lists.newArrayList();
        }
    }

}
