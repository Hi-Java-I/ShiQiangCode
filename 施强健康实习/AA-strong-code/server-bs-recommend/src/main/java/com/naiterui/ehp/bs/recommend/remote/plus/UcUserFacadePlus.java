package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.erp.query.model.StaffVo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.ProjectPatientInfoDTO;
import com.drstrong.health.common.dto.medicationcycle.PatientGroupDTO;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.bd.BdAccompanyExtInfoVO;
import com.drstrong.health.common.vo.user.ActivityItemBusinessVO;
import com.drstrong.health.user.api.*;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.UpdateScaleResultProfileDTO;
import com.drstrong.health.user.dto.request.DoctorJoinRequest;
import com.drstrong.health.user.dto.request.activity.ActivityProjectPatientBatchQueryRequest;
import com.drstrong.health.user.dto.request.activity.ActivityProjectPatientGroupQueryRequest;
import com.drstrong.health.user.dto.request.activity.ActivityJoinRequest;
import com.drstrong.health.user.dto.response.DoctorJoinProjectInfoDTO;
import com.drstrong.health.user.dto.response.UcScanRecordResponse;
import com.drstrong.health.user.dto.response.activity.ActivityJoinResponse;
import com.drstrong.health.user.vo.BsUserDoctorVO;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.UserVO;
import com.drstrong.health.user.vo.activity.ActivityProjectPatientGroupDetailVO;
import com.drstrong.health.user.vo.activity.ActivityProjectPatientGroupSimpleVO;
import com.drstrong.health.user.vo.doctor.DoctotIdInfoVO;
import com.drstrong.health.user.vo.scale.ScaleCenterResultVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.remote.IStaffFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IUserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.util.*;


@Component
@Slf4j
public class UcUserFacadePlus {

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private IStaffFeignClient iStaffFeignClient;

    @Resource
    private ActivityProjectPatientGroupFacade activityProjectPatientGroupFacade;

    @Resource
    private PatientFollowPhaseFacade patientFollowPhaseFacade;

    @Resource
    private IUserFeignClient userFeignClient;

    @Resource
    private ActivityProjectPatientFacade activityProjectPatientFacade;

    @Resource
    private DrDepartmentFacade drDepartmentFacade;

    @Resource
    private UcUserSourceFacade ucUserSourceFacade;

    @Resource
    private ScaleCenterFacade scaleCenterFacade;

    public List<String> selectAllEffectiveBdErpId() {
        List<String> result = new ArrayList<>();
        try {
            Result<List<String>> response = ucUserFacade.selectAllEffectiveBdErpId();
            if (response.isSuccess() && CollUtil.isNotEmpty(response.getData())) {
                result = response.getData();
            }
        } catch (Exception e) {
            log.error("所有有效BD erpId集合信息错误", e);
            return Collections.emptyList();
        }
        return result;
    }

    public BsUserInfoVO selectBdByUcUserId(Long ucUserId) {
        log.info("根据ucUserId查询bd,ucUserId:{}", ucUserId);
        BsUserInfoVO bsUserInfoVO = null;
        try {
            Result<BsUserInfoVO> userInfoVOResult = ucUserFacade.selectByUcUserId(ucUserId);
            if (userInfoVOResult.isSuccess()) {
                bsUserInfoVO = userInfoVOResult.getData();
            }
        } catch (Exception e) {
            log.error("根据ucUserId查询bd信息异常,e:{}", e);
        }
        return bsUserInfoVO;
    }

    public List<BsUserInfoVO> selectByUcUserIds(List<Long> ucUserIdList) {
        List<BsUserInfoVO> bsUserInfoVO = null;
        try {
            Result<List<BsUserInfoVO>> userInfoVOResult = ucUserFacade.selectByUcUserIds(ucUserIdList);
            if (userInfoVOResult.isSuccess()) {
                bsUserInfoVO = userInfoVOResult.getData();
            }
        } catch (Exception e) {
            log.error("根据bdUcId查询bd信息异常,e:{}", e);
        }
        return bsUserInfoVO;
    }

    public List<BsUserInfoVO> selectBDByUcDoctorIds(List<Long> ucDoctorIds) {
        log.info("根据doctorId查询绑定bd,doctorId:{}", ucDoctorIds);
        List<BsUserInfoVO> bsUserInfoVO = null;
        try {
            Result<List<BsUserInfoVO>> userInfoVOResult = ucUserFacade.selectBDByDoctorIds(ucDoctorIds);
            if (userInfoVOResult.isSuccess()) {
                bsUserInfoVO = userInfoVOResult.getData();
            }
        } catch (Exception e) {
            log.error("根据doctorId查询绑定bd,doctorId:{}", ucDoctorIds, e);
        }
        return bsUserInfoVO;
    }

    public BsUserInfoVO selectBDByOldDoctorId(Long doctorId) {
        log.info("根据doctorId查询绑定bd,doctorId:{}", doctorId);
        BsUserInfoVO bsUserInfoVO = null;
        try {
            Result<BsUserInfoVO> userInfoVOResult = ucUserFacade.selectBDByOldDoctorId(doctorId);
            if (userInfoVOResult.isSuccess()) {
                bsUserInfoVO = userInfoVOResult.getData();
            }
        } catch (Exception e) {
            log.error("根据doctorId查询绑定bd,doctorId:{}", doctorId, e);
        }
        return bsUserInfoVO;
    }

    public List<BsUserDoctorVO> selectBDByDoctorIds(List<Long> doctorIdList) {
        List<BsUserDoctorVO> result = Lists.newArrayList();
        try {
            Result<List<BsUserDoctorVO>> userInfoVOResult = ucUserFacade.selectByDoctorIdListAndUdStatus(doctorIdList, 0);
            if (userInfoVOResult.isSuccess()) {
                result.addAll(userInfoVOResult.getData());

            }
        } catch (Exception e) {
            log.error("根据doctorId查询bd信息异常,doctorIdList:{}", doctorIdList, e);
        }
        return result;
    }

    public List<BsUserInfoVO> selectByIds(List<Long> businessIdList) {
        List<BsUserInfoVO> result = Lists.newArrayList();
        try {
            Result<List<BsUserInfoVO>> userInfoVOResult = ucUserFacade.selectByIds(businessIdList);
            if (userInfoVOResult.isSuccess()) {
                result.addAll(userInfoVOResult.getData());
            }
        } catch (Exception e) {
            log.error("根据businessId查询bd信息异常,businessIdList:{}", businessIdList, e);
        }
        return result;
    }

    public List<DoctotIdInfoVO> selectDoctorUcIdByBD(List<String> erpIdList) {
        List<DoctotIdInfoVO> result = Lists.newArrayList();
        try {
            Result<List<DoctotIdInfoVO>> userInfoVOResult = ucUserFacade.selectDoctorUcIdByBD(erpIdList);
            if (userInfoVOResult.isSuccess()) {
                result.addAll(userInfoVOResult.getData());

            }
        } catch (Exception e) {
            log.error("根据erpId查询bd信息异常,erpIdList:{}", erpIdList, e);
        }
        return result;
    }

    public List<StaffVo> baseInfoList(List<String> erpIdList) {
        List<StaffVo> result = Lists.newArrayList();
        try {
            List<List<String>> partitionList = Lists.partition(erpIdList, 100);
            for (List<String> strings : partitionList) {
                cn.strong.common.base.Result<List<StaffVo>> listResult = iStaffFeignClient.baseInfoList(strings);
                log.info("baseInfoList listResult:{}", JSONObject.toJSON(listResult));
                if (listResult.getSuccess()) {
                    result.addAll(listResult.getData());
                }
            }
        } catch (Exception e) {
            log.error("根据erpId查询bd信息异常,erpIdList:{}", erpIdList, e);
        }
        return result;
    }

    public BsUserInfoVO selectBdByUcDoctorId(Long ucDoctorId) {
        log.info("根据ucDoctorId查询bd,ucDoctorId:{}", ucDoctorId);
        BsUserInfoVO bsUserInfoVO = null;
        try {
            Result<BsUserInfoVO> userInfoVOResult = ucUserFacade.selectBDByDoctorId(ucDoctorId);
            if (userInfoVOResult.isSuccess()) {
                bsUserInfoVO = userInfoVOResult.getData();
            }
        } catch (Exception e) {
            log.error("根据ucDoctorId查询bd信息异常,e:{}", e);
        }
        return bsUserInfoVO;
    }

    public SimpleUcUserVO getSimpleUcUserInfoByEprId(String erpId) {
        log.info("根据erpId查询,ucDoctorId:{}", erpId);
        SimpleUcUserVO bsUserInfoVO = null;
        try {
            Result<SimpleUcUserVO> userInfoVOResult = ucUserFacade.getSimpleUcUserInfoByEprId(erpId);
            if (userInfoVOResult.isSuccess()) {
                bsUserInfoVO = userInfoVOResult.getData();
            }
        } catch (Exception e) {
            log.error("根据erpId查询bd信息异常,e:{}", e);
        }
        return bsUserInfoVO;
    }

    public BsUserInfoVO selectById(Long businessId) {
        log.info("根据businessId查询,businessId:{}", businessId);
        BsUserInfoVO bsUserInfoVO = null;
        try {
            Result<BsUserInfoVO> userInfoVOResult = ucUserFacade.selectById(businessId);
            if (userInfoVOResult.isSuccess()) {
                bsUserInfoVO = userInfoVOResult.getData();
            }
        } catch (Exception e) {
            log.error("根据businessId查询bd信息异常,e:{}", e);
        }
        return bsUserInfoVO;
    }


    public List<ActivityProjectPatientGroupSimpleVO> getPatientGroupBatchPost(ActivityProjectPatientBatchQueryRequest request) {
        try {
            Result<List<ActivityProjectPatientGroupSimpleVO>> result = activityProjectPatientGroupFacade.getPatientGroupBatchPost(request);
            log.info("invoke UserFeignPlus.getPatientGroupBatchPost()入参：{}， result;{}", JSON.toJSONString(request), JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
            return Lists.newArrayList();
        } catch (Exception e) {
            log.error("[user服务调用异常:getPatientGroupBatchPost]", e);
            throw new BusinessException("查询医患入组信息异常");
        }
    }


    public void batchSavePatientFollowupPhase(List<PatientGroupDTO> request) {
        try {
            Result<Void> result = patientFollowPhaseFacade.batchSavePatientFollowupPhase(request);
            log.info("invoke UserFeignPlus.batchSavePatientFollowupPhase()入参：{}， result;{}", JSON.toJSONString(request), JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return ;
            }
            throw new BusinessException("批量保存随访阶段及定时任务失败");
        } catch (Exception e) {
            log.error("[user服务调用异常:batchSavePatientFollowupPhase]", e);
            throw new BusinessException("批量保存随访阶段及定时任务失败");
        }
    }

    public ActivityProjectPatientGroupDetailVO getJoinPatientGroupValue(Long id, Long ucDoctorId, Long ucPatientId) {
        try {
            Result<ActivityProjectPatientGroupDetailVO> result = activityProjectPatientGroupFacade.getJoinPatientGroupValue(id, ucDoctorId, ucPatientId);
            log.info("invoke UserFeignPlus.getJoinPatientGroupValue()入参：{}，入参：{}，入参：{}， result;{}", id, ucDoctorId, ucPatientId, JSON.toJSONString(result));
            if (result.isSuccess() && Objects.nonNull(result.getData())) {
                return result.getData();
            }
            return null;
        } catch (Exception e) {
            log.error("[user服务调用异常:getJoinPatientGroupValue]", e);
            throw new BusinessException("getJoinPatientGroupValue");
        }
    }

    public List<ActivityJoinResponse> joinProjectDoctorAndPatient(Integer userType, Long ucUserId) {
        log.info("查询医生所处项目入参 userType:{}, ucUserId:{}", userType, ucUserId);
        try {
            ActivityJoinRequest activityJoinRequest = new ActivityJoinRequest();
            activityJoinRequest.setUserType(userType);
            activityJoinRequest.setUcUserId(ucUserId);
            Result<List<ActivityJoinResponse>> result = userFeignClient.joinProjectDoctorAndPatient(activityJoinRequest);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("查询医生所处项目异常，e:", e);
            return Lists.newArrayList();
        }
        return Lists.newArrayList();
    }

    public ProjectPatientInfoDTO PatientPoolAndShareCase(Long ucDoctorId, Long ucPatientId) {
        log.info("查询医患是否在患者池入参 ucDoctorId:{}, ucPatientId:{}", ucDoctorId, ucPatientId);
        try {
            Result<ProjectPatientInfoDTO> result = userFeignClient.PatientPoolAndShareCase(ucDoctorId, ucPatientId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("查询医患是否在患者池异常，e:", e);
        }
        return null;
    }

    /**
     * 查询医生加入项目时间，和项目结束时间
     * @param doctorJoinRequest
     * @return
     */
    public DoctorJoinProjectInfoDTO queryDoctorJoinProjectInfo(DoctorJoinRequest doctorJoinRequest) {
        try {
            Result<DoctorJoinProjectInfoDTO> result = activityProjectPatientFacade.queryDoctorJoinProjectInfo(doctorJoinRequest);
            log.info("invoke UserFeignPlus.queryDoctorJoinProjectInfo()入参：{}， result;{}", JSON.toJSONString(doctorJoinRequest), JSON.toJSONString(result));
            if (result.isSuccess()) {
                return result.getData();
            }
            return null;
        } catch (Exception e) {
            log.error("[user服务调用异常:queryDoctorJoinProjectInfo]", e);
            throw new BusinessException("查询医生加入项目时间信息异常");
        }
    }

    public PatientPersonalDoctorDTO selectDoctorPatientBinding(Long ucPatientId, Long ucDoctorId) {
        try {
            log.info("获取医患绑定关系入参 ucPatientId:{}, ucDoctorId:{}", ucPatientId, ucDoctorId);
            Result<PatientPersonalDoctorDTO> result = ucUserFacade.selectDoctorPatientBinding(ucPatientId, ucDoctorId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("获取医患绑定关系失败:", e);
        }
        return null;
    }

    public Map<Long, String> selectNameMapByIdList(List<Long> deptIdList) {
        try {
            log.info("根据ID批量查询科室入参 deptIdList:{}", deptIdList);
            Result<Map<Long, String>> result = drDepartmentFacade.selectNameMapByIdList(deptIdList);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("根据ID批量查询科室失败:", e);
        }
        return null;
    }

    public void syncRemarkFromRecom(List<BdAccompanyExtInfoVO> bdAccompanyExtInfoVOList){
        log.info("syncRemarkFromRecom入参:{}", JSON.toJSONString(bdAccompanyExtInfoVOList));
        try {
            Result<Void> result = userFeignClient.syncRemarkFromRecom(bdAccompanyExtInfoVOList);
            log.info("syncRemarkFromRecom result:{}", JSON.toJSONString(result));
        } catch (Exception e) {
            log.error("syncRemarkFromRecom异常:", e);
        }
    }

    public List<Long> getProjectIdByUcDoctorId(Long ucDoctorId) {
        if (ObjectUtil.isNull(ucDoctorId)) {
            return Lists.newArrayList();
        }
        log.info("查询医生所处项目入参 ucDoctorId:{}", ucDoctorId);
        try {
            Result<List<Long>> result = activityProjectPatientFacade.getProjectIdByUcDoctorId(ucDoctorId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("查询医生所处项目异常，e:", e);
            return Lists.newArrayList();
        }
        return Lists.newArrayList();
    }
    public UserVO getUserPhoneById(Long id) {
        try {
            Result<UserVO> result = ucUserFacade.getUserPhoneById(id);
            log.info("invoke UserFeignPlus.getUserPhoneById入参：{}， result;{}", id, JSON.toJSONString(result));
            if (result.isSuccess()) {
                return result.getData();
            }
            return null;
        } catch (Exception e) {
            log.error("[user服务调用异常:queryDoctorJoinProjectInfo]", e);
            throw new BusinessException("查询医生加入项目时间信息异常");
        }
    }

    public UcScanRecordResponse queryLastSmartScan(String remark, List<Integer> sources) {
        try {
            log.info("查询用户最近一次扫码入参 remark:{},sources:{}", remark, sources);
            Result<UcScanRecordResponse> result = ucUserSourceFacade.queryLastSmartScan(remark, sources);
            log.info("invoke UserFeignPlus.queryLastSmartScan入参：{}， result;{}", remark, JSON.toJSONString(result));
            if (result.isSuccess()) {
                return result.getData();
            }
            return null;
        } catch (Exception e) {
            log.error("[user服务调用异常:queryLastSmartScan]", e);
            return null;
        }
    }


    public List<ScaleCenterResultVO> queryScaleCenterResultByResultIds(List<Long> resultIdList) {
        if (CollectionUtil.isEmpty(resultIdList)) {
            return Lists.newArrayList();
        }
        try {
            log.info("根据ID列表查询量表中心关联结果记录入参 idList:{}", resultIdList);
            Result<List<ScaleCenterResultVO>> result = scaleCenterFacade.queryScaleCenterResultByResultIds(resultIdList);
            if (ObjectUtil.isNotNull(result) && ObjectUtil.isNotNull(result.getData()) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("根据ID列表查询量表中心关联结果记录失败:", e);
        }
        return Lists.newArrayList();
    }

    public List<ScaleCenterResultVO> queryScaleCenterResultByNameAndFirstPinyin(String keyStr) {
        if (StrUtil.isEmpty(keyStr)) {
            return Lists.newArrayList();
        }
        try {
            log.info("根据填写人名称和首字母拼音查询量表中心关联结果记录入参 keyStr:{}", keyStr);
            Result<List<ScaleCenterResultVO>> result = scaleCenterFacade.queryScaleCenterResultByNameAndFirstPinyin(keyStr);
            if (ObjectUtil.isNotNull(result) && ObjectUtil.isNotNull(result.getData()) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("根据填写人名称和首字母拼音查询量表中心关联结果记录失败:", e);
        }
        return Lists.newArrayList();
    }

    public void updateScaleCenterResultProfileInfo(UpdateScaleResultProfileDTO updateScaleResultProfileDTO) {
        if (ObjectUtil.isNull(updateScaleResultProfileDTO)) {
            return;
        }
        try {
            log.info("修改量表填写结果就诊人信息入参 updateScaleResultProfileDTO:{}", updateScaleResultProfileDTO);
            Result<Void> result = scaleCenterFacade.updateScaleCenterResultProfileInfo(updateScaleResultProfileDTO);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("修改量表填写结果就诊人信息失败 updateScaleResultProfileDTO:{}", updateScaleResultProfileDTO);
            }
        } catch (Exception e) {
            log.error("修改量表填写结果就诊人信息报错:", e);
        }
    }
}
