package com.naiterui.ehp.bs.patient.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.*;
import com.drstrong.health.user.dto.DoctorTeamPatientInfoDTO;
import com.drstrong.health.user.dto.request.DoctorTeamVestRequest;
import com.drstrong.health.user.dto.request.activity.ActivityRecordPageRequest;
import com.drstrong.health.user.dto.request.patient.ImproveInformationRequest;
import com.drstrong.health.user.dto.request.remarkInfo.QueryRemarkRequest;
import com.drstrong.health.user.dto.response.DoctorTeamVestResponse;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.vo.remark.PatientRemarkVO;
import com.drstrong.health.user.vo.scale.ScaleSimpleVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/5/14 16:16
 */
@Component
@Slf4j
public class UserFeignClientPlus {

    @Resource
    private DoctorFacade doctorFacade;

    @Resource
    private ActivityProjectScaleRecordFacade activityProjectScaleRecordFacade;

    @Resource
    private ActivityProjectManageFacade activityProjectManageFacade;

    @Resource
    private ScaleCenterFacade scaleCenterFacade;

    @Resource
    private RemarkInfoFacade remarkInfoFacade;

    @Resource
    private PatientFacade patientFacade;

    public Long initDoctorTeamPatientInfo(DoctorTeamPatientInfoDTO req) {
        try {
            log.info("UserFeignClientPlus.initDoctorTeamPatientInfo,request:{}", JSONObject.toJSONString(req));
            Result<Long> result = doctorFacade.initDoctorTeamPatientInfo(req);
            if ("0".equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[UserFeignClientPlus.initDoctorTeamPatientInfo]", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public ActivityManageInfoResponse getByCode(String code) {
        try {
            log.info("UserFeignClientPlus.getByCode,code:{}", code);
            Result<ActivityManageInfoResponse> result = activityProjectManageFacade.getByCode(code);
            if ("0".equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[UserFeignClientPlus.getByCode]", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public Long getCityIdFromScaleResult(ActivityRecordPageRequest request) {
        try {
            log.info("UserFeignClientPlus.getCityIdFromScaleResult,req:{}", JSONObject.toJSONString(request));
            Result<Long> result = activityProjectScaleRecordFacade.getCityIdFromScaleResult(request);
            if ("0".equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[UserFeignClientPlus.getCityIdFromScaleResult]", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public List<DoctorTeamVestResponse> batchDoctorTeamVest(List<DoctorTeamVestRequest> request) {
        try {
            log.info("UserFeignClientPlus.batchDoctorTeamVest,req:{}", JSONObject.toJSONString(request));
            Result<List<DoctorTeamVestResponse>> result = doctorFacade.batchDoctorTeamVest(request);
            if ("0".equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[UserFeignClientPlus.batchDoctorTeamVest]", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public List<ScaleSimpleVO> queryScaleSimpleListByIds(List<Long> scaleCenterIdList) {
        try {
            log.info("根据量表中心ID查询量表记录，scaleCenterIdList={}", scaleCenterIdList);
            if (CollectionUtil.isEmpty(scaleCenterIdList)) {
                return Lists.newArrayList();
            }
            Result<List<ScaleSimpleVO>> result = scaleCenterFacade.queryScaleSimpleListByIds(scaleCenterIdList);
            if (ObjectUtil.isNull(result) || CollectionUtil.isEmpty(result.getData()) || !result.isSuccess()) {
                log.warn("根据量表中心ID查询量表记录失败, scaleCenterIdList={}", scaleCenterIdList);
                return Lists.newArrayList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("根据量表中心ID查询量表记录报错, scaleCenterIdList={}, error:", scaleCenterIdList, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<PatientRemarkVO> getRemarklist(QueryRemarkRequest request) {
        try {
            log.info("查询备注信息，request={}", request);
            if (request == null) {
                return Lists.newArrayList();
            }
            Result<List<PatientRemarkVO>> result = remarkInfoFacade.getRemarklist(request);
            if (ObjectUtil.isNull(result) || CollectionUtil.isEmpty(result.getData()) || !result.isSuccess()) {
                log.warn("查询备注信息, request={}, result={}", request, result);
                return Lists.newArrayList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("查询备注信息报错, getRemarklist={}, error:", request, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void improveInformationFromProfile(ImproveInformationRequest improveInformationRequest) {
        try {
            log.info("本人就诊人更新时患者完善信息入参：{}", JSON.toJSONString(improveInformationRequest));
            Result<Void> result = patientFacade.improveInformationFromProfile(improveInformationRequest);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("本人就诊人更新时患者完善信息失败，{}", JSON.toJSONString(improveInformationRequest));
                throw new BusinessException("本人就诊人更新时患者完善信息 失败");
            }
        } catch (Exception e) {
            log.error("本人就诊人更新时患者完善信息 错误", e);
        }
    }
}
