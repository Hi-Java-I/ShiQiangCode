package com.drstrong.health.assistant.feign.pro;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.*;
import com.drstrong.health.user.dto.MatchUserByNameDTO;
import com.drstrong.health.user.dto.PatientFollowupSevenDayQueryDTO;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.request.UserSearchRequest;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import com.drstrong.health.user.vo.*;
import com.drstrong.health.user.vo.activity.PatientFollowupSevenDayQueryVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author liping
 * @since 2023/8/28
 */
@Component
@Slf4j
public class UserFeignPlus {

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private UcUserSourceFacade ucUserSourceFacade;

    @Resource
    private DhDoctorHelperFacade dhDoctorHelperFacade;

    @Resource
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Resource
    private PatientFollowPhaseFacade patientFollowPhaseFacade;

    @Resource
    private ActivityProjectScaleRecordFacade activityProjectScaleRecordFacade;

    @Resource
    private ActivityProjectManageFacade activityProjectManageFacade;

    public List<BsUserDoctorVO> selectByDoctorIdListAndUdStatus(List<Long> doctorIdList, Integer udStatus) {
        try {
            Result<List<BsUserDoctorVO>> result = ucUserFacade.selectByDoctorIdListAndUdStatus(doctorIdList, udStatus);
            if (result != null && Objects.equals(result.getCode(), "0") && CollUtil.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[user服务调用异常:selectByDoctorIdListAndUdStatus]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public String getUserNameByAccountTypeAndUcUserId(Integer accountType, Long ucUserId) {
        if (null == accountType || null == ucUserId) {
            return CharSequenceUtil.EMPTY;
        }

        try {
            Result<String> result = ucUserFacade.getUserNameByAccountTypeAndUcUserId(accountType, ucUserId);
            if (null != result && result.isSuccess()) {
                return null != result.getData() ? result.getData() : String.valueOf(ucUserId);
            }
        } catch (Exception e) {
            log.error("根据账号类型和用户ID获取姓名失败 accountType:{} , ucUserId:{}", accountType, ucUserId, e);
        }
        return CharSequenceUtil.EMPTY;
    }

    public List<UserScanResponse> getScanListByRequest(UserSearchRequest userSearchRequest) {
        try {
            log.info("USER服务调用getScanListByRequest参数：{}", userSearchRequest);
            Result<List<UserScanResponse>> result = ucUserSourceFacade.getScanListByRequest(userSearchRequest);
            log.info("USER服务调用getScanListByRequest返回结果：{}", result);
            if (result != null && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[USER服务调用异常:ucUserSourceFacade-getScanListByRequest] userSearchRequest :{},result:{}", userSearchRequest, result.getMsg());
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:ucUserSourceFacade-getScanListByRequest]", e);
        }
        return new ArrayList<>();
    }

    public List<UcUserInfoVO> matchingByNames(MatchUserByNameDTO matchUserByNameDTO) {
        try {
            log.info("USER服务调用 matchingByNames 参数 matchUserByNameDTO：{}", matchUserByNameDTO);
            Result<List<UcUserInfoVO>> result = ucUserFacade.matchingByNames(matchUserByNameDTO);
            log.info("USER服务调用 matchingByNames 返回结果：{}", result);
            if (result != null && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[USER服务调用异常:matchingByNames] matchUserByNameDTO：{}，result:{}", matchUserByNameDTO, result);
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:ucUserSourceFacade-matchUserByNameDTO]", e);
        }
        return null;
    }

    public List<SimpleUcUserVO> getUcUserInfoByIds(List<Long> ucUserIds) {
        try {
            log.info("USER服务调用 getUcUserInfoByIds 参数 ucUserIds：{}", ucUserIds);
            Result<List<SimpleUcUserVO>> result = ucUserFacade.getUcUserInfoByIds(ucUserIds);
            log.info("USER服务调用 getUcUserInfoByIds 返回结果：{}", result);
            if (result != null && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[USER服务调用异常:getUcUserInfoByIds] ucUserIds：{}，result:{}", ucUserIds, result);
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:getUcUserInfoByIds-ucUserIds]", e);
        }
        return null;
    }



    public PatientPersonalDoctorDTO selectDoctorPatientBinding(Long ucPatientId, Long ucDoctorId) {
        try {
            log.info("USER服务调用selectDoctorPatientBinding参数ucPatientId：{}，ucDoctorId：{}", ucPatientId, ucDoctorId);
            Result<PatientPersonalDoctorDTO> result = ucUserFacade.selectDoctorPatientBinding(ucPatientId, ucDoctorId);;
            log.info("USER服务调用selectDoctorPatientBinding返回结果：{}", result);
            if (result != null && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[USER服务调用异常:selectDoctorPatientBinding] ucPatientId：{}，ucDoctorId：{}，result:{}", ucPatientId, ucDoctorId, result);
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:ucUserSourceFacade-getScanListByRequest]", e);
        }
        return null;
    }

    public BsUserInfoVO selectBdByUcUserId(Long ucUserId) {
        try {
            log.info("USER服务调用selectByUcUserId参数ucUserId：{}", ucUserId);
            Result<BsUserInfoVO> result = ucUserFacade.selectByUcUserId(ucUserId);
            log.info("USER服务调用selectByUcUserId返回结果：{}", result);
            if (result != null && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[USER服务调用异常:selectByUcUserId] ucUserId：{},result:{}", ucUserId, result);
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:ucUserFacade-selectByUcUserId]", e);
        }
        return null;
    }

    public DoctorHelperInfoVO queryDhByUcUserId(Long ucUserId) {
        try {
            log.info("USER服务调用queryByUcUserId参数ucUserId：{}", ucUserId);
            Result<DoctorHelperInfoVO> result = dhDoctorHelperFacade.queryByUcUserId(ucUserId);
            log.info("USER服务调用queryByUcUserId返回结果：{}", result);
            if (result != null && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[USER服务调用异常:queryByUcUserId] ucUserId：{},result:{}", ucUserId, result);
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:DhDoctorHelperFacade-selectByUcUserId]", e);
        }
        return null;
    }

    public List<DaDoctorAssistantVO> getDaUcUserInfoByIds(List<Long> ucUserIds) {
        try {
            log.info("USER服务调用 getDaUcUserInfoByIds 参数 ucUserIds：{}", ucUserIds);
            Result<List<DaDoctorAssistantVO>> result = daDoctorAssistantFacade.selectByUcUserIds(ucUserIds);
            log.info("USER服务调用 getDaUcUserInfoByIds 返回结果：{}", result);
            if (result != null && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[USER服务调用异常:getDaUcUserInfoByIds] ucUserIds：{}，result:{}", ucUserIds, result);
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:getDaUcUserInfoByIds-ucUserIds]", e);
        }
        return null;
    }

    public Long getBdUcUserIdByDoctorId(Long ucDoctorId) {
        try {
            Result<Long> result = ucUserFacade.getBdUcUserIdByDoctorId(ucDoctorId);
            if (!result.isSuccess()) {
                log.error("根据ucDoctorId查询BD用户中心Id信息失败，ucDoctorId:{},result:{}", ucDoctorId, result);
                return null;
            }
            log.info("根据ucDoctorId查询BD用户中心Id信息成功，ucDoctorId:{},result:{}", ucDoctorId, result);
            return result.getData();
        } catch (Exception e) {
            log.error("根据ucDoctorId查询BD用户中心Id信息失败，error:{}", JSONObject.toJSONString(e));
            return null;
        }
    }

    public List<PatientPersonalDoctorDTO> selectPatientBindingUnConsult(LocalDateTime createTime) {
        try {
            Result<List<PatientPersonalDoctorDTO>> result = ucUserFacade.selectPatientBindingUnConsult(createTime);
            log.info("USER服务调用selectPatientBindingUnConsult获取查询患者已绑定医生未发起问诊返回结果：{}", result);
            if (result.isSuccess() && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:ucUserSourceFacade-selectPatientBindingUnConsult]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return new ArrayList<>();
    }

    public List<PatientPersonalDoctorDTO> selectPatientBindingByUcPatientIds(List<Long> ucPatientIds) {
        try {
            log.info("USER服务调用selectPatientBindingByUcPatientIds参数ucPatientIds：{}", ucPatientIds);
            Result<List<PatientPersonalDoctorDTO>> result = ucUserFacade.selectPatientBindingByUcPatientIds(ucPatientIds);
            log.info("USER服务调用selectPatientBindingByUcPatientIds返回结果：{}", result);
            if (result.isSuccess() && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:ucUserSourceFacade-selectPatientBindingByUcPatientIds]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return new ArrayList<>();
    }

    public List<PatientFollowupSevenDayQueryVO> patientFollowPhaseForBeforeAfterSevenDay(PatientFollowupSevenDayQueryDTO queryDTO) {
        try {
            log.info("USER服务调用patientFollowPhaseForBeforeAfterSevenDay参数queryDTO：{}", queryDTO);
            Result<List<PatientFollowupSevenDayQueryVO>> result = patientFollowPhaseFacade.patientFollowPhaseForBeforeAfterSevenDay(queryDTO);
            log.info("USER服务调用patientFollowPhaseForBeforeAfterSevenDay返回结果：{}", result);
            if (result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:ucUserSourceFacade-selectPatientBindingByUcPatientIds]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return new ArrayList<>();
    }

    public ActivityRecordResponse getRecordById(Long id) {
        try {
            log.info("USER服务调用getRecordById参数id：{}", id);
            Result<ActivityRecordResponse> result = activityProjectScaleRecordFacade.getRecordById(id);
            log.info("USER服务调用getRecordById参数id：{}", result);
            if (result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[USER服务调用getRecordById参数id]", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public ActivityManageInfoResponse getByCode(String projectCode) {
        try {
            log.info("USER服务调用getByCode参数code：{}", projectCode);
            Result<ActivityManageInfoResponse> result = activityProjectManageFacade.getByCode(projectCode);
            log.info("USER服务调用getByCode参数result：{}", result);
            if (result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[USER服务调用getByCode]", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public ActivityManageInfoResponse queryActivityManageInfoByProjectId(Long id) {
        try {
            log.info("USER服务调用queryActivityManageInfoByProjectId参数id：{}", id);
            Result<ActivityManageInfoResponse> result = activityProjectManageFacade.queryActivityManageInfoByProjectId(id);
            log.info("USER服务调用queryActivityManageInfoByProjectId参数result：{}", result);
            if (result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[USER服务调用queryActivityManageInfoByProjectId]", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public void sendGnqScaleResultToMsg(Integer groupType, Long ucPatientId, Long ucDoctorId, Long scaleRecordId) {
        try {
            log.info("USER服务调用sendGnqScaleResultToMsg参数groupType：{} ucPatientId:{} ucDoctorId:{} scaleRecordId:{}", groupType,ucPatientId,ucDoctorId,scaleRecordId);
            Result<Void> result = activityProjectScaleRecordFacade.sendGnqScaleResultToMsg(groupType,ucPatientId,ucDoctorId,scaleRecordId);
            log.info("USER服务调用sendGnqScaleResultToMsg参数result：{}", result);
            if (result.isSuccess()) {
                return;
            }
        } catch (Exception e) {
            log.error("[USER服务调用sendGnqScaleResultToMsg]", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public SimpleUcUserVO getSimpleUcUserInfoByEprId(String erpId) {
        try {
            log.info("USER服务调用getSimpleUcUserInfoByEprId参数erpId：{}", erpId);
            Result<SimpleUcUserVO> result = ucUserFacade.getSimpleUcUserInfoByEprId(erpId);
            log.info("USER服务调用getSimpleUcUserInfoByEprId参数result：{}", result);
            if (result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[USER服务调用getSimpleUcUserInfoByEprId]", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public Integer getSourceByCode(String projectCode) {
        try {
            log.info("USER服务调用getSourceByCode参数code：{}", projectCode);
            Result<Integer> result = activityProjectManageFacade.getSourceByCode(projectCode);
            log.info("USER服务调用getSourceByCode参数result：{}", result);
            if (result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[USER服务调用getSourceByCode]", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }
}