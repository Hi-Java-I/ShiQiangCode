package com.drstrong.health.assistant.feign.pro;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.feign.IDoctorFeignClient;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.dto.DoctorTeamPatientInfoDTO;
import com.drstrong.health.user.dto.request.activity.DoctorTeamPatientInfoListRequest;
import com.drstrong.health.user.vo.doctor.DoctorTeamPatientInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RQueue;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author liping
 * @since 2023/8/25
 */
@Component
@Slf4j
public class DoctorFeignPlus {

    @Resource
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private DoctorFacade doctorFacade;

    public List<Long> filterNoOpenSwitchDoctorIdList(List<Long> doctorIdList) {
        try {
            CommonResponse<List<Long>> response = doctorFeignClient.filterNoOpenSwitchDoctorIdList(doctorIdList);
            if (response != null && response.isSuccess() && CollUtil.isNotEmpty(response.getData())) {
                return response.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[doctor服务调用异常:filterNoOpenSwitchDoctorIdList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public DoctorVO selectByUcUserId(Long doctorId) {
        try {
            Result<DoctorVO> result = doctorFacade.selectByUcUserId(doctorId);
            if (result != null && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[doctor服务调用异常:selectByUcUserId]", e);
        }
        return null;
    }

    public List<DoctorVO> selectByUcUserId(List<Long> ucDoctorIdList) {
        try {
            Result<List<DoctorVO>> result = doctorFacade.selectByUcUserIdsPost(ucDoctorIdList);
            if (result != null && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[doctor服务调用异常:selectByUcUserId]", e);
        }
        return new ArrayList<>();
    }

    public List<DoctorTeamPatientInfoVO> queryDoctorTeamPatientInfo(DoctorTeamPatientInfoListRequest request) {
        try {
            log.info("doctorFeignPlus.queryDoctorTeamPatientInfo, request:{}", JSONObject.toJSONString(request));
            Result<List<DoctorTeamPatientInfoVO>> result = doctorFacade.queryDoctorTeamPatientInfo(request);
            if (result != null && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[user服务调用异常:queryDoctorTeamPatientInfo]", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public void updateBindStatus(DoctorTeamPatientInfoDTO request) {
        try {
            log.info("doctorFeignPlus.updateBindStatus, request:{}", JSONObject.toJSONString(request));
            Result<Void> result = doctorFacade.updateBindStatus(request);
            if (result != null && result.isSuccess()) {
                return;
            }
        } catch (Exception e) {
            log.error("[user服务调用异常:updateBindStatus]", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public void updateBatchBindStatus(DoctorTeamPatientInfoDTO request) {
        try {
            log.info("doctorFeignPlus.updateBatchBindStatus, request:{}", JSONObject.toJSONString(request));
            Result<Void> result = doctorFacade.updateBatchBindStatus(request);
            if (result != null && result.isSuccess()) {
                return;
            }
        } catch (Exception e) {
            log.error("[user服务调用异常:updateBatchBindStatus]", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public Boolean queryHospitalPushFollowup(Long ucDoctorId) {
        try {
            Result<Boolean> result = doctorFeignClient.queryHospitalPushFollowup(ucDoctorId);
            log.info("doctorFeignPlus.queryHospitalPushFollowup, request:{},result:{}", JSONObject.toJSONString(ucDoctorId), JSON.toJSONString(result));
            if (result != null && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[doctor服务调用异常:queryHospitalPushFollowup]", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public DoctorVO selectById(Long doctorId) {
        try {
            Result<DoctorVO> result = doctorFacade.selectById(doctorId);
            if (result != null && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[doctor服务调用异常:selectByUcUserId]", e);
        }
        return null;
    }

    public DoctorVO selectByUcDoctorId(Long ucDoctorId) {
        DoctorVO doctorVO = new DoctorVO();
        try {
            log.info("selectByUcDoctorId param:{}", ucDoctorId);
            Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucDoctorId);
            log.info("selectByUcDoctorId result:{}", result);
            doctorVO = result.getData();
        } catch (Exception e) {
            log.error("获取医生信息失败 e:{}", e.toString());
        }
        return doctorVO;
    }

}
