package com.naiterui.ehp.bs.doctor.remote.pro;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.activity.ActivityProjectPatientDTO;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.activity.ActivityProjectPatientDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.activityGroup.ActivityProjectDoctorInfoVO;
import com.drstrong.health.common.vo.activityGroup.ProjectManagerInfoVO;
import com.drstrong.health.user.api.ActivityProjectManageFacade;
import com.drstrong.health.user.api.ActivityProjectPatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.api.UcUserSourceFacade;
import com.drstrong.health.user.dto.UcUserSourceInfoDTO;
import com.drstrong.health.user.dto.request.activity.ActivityJoinRequest;
import com.drstrong.health.user.dto.request.activity.ActivityManageInfoRequest;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.ThirdPartyUserStatusVO;
import com.drstrong.health.user.vo.UserJoinProjectInfoVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bs.doctor.dao.IBsUserInfoDao;
import com.naiterui.ehp.bs.doctor.domain.BsUserInfo;
import com.naiterui.ehp.bs.doctor.fegin.IUserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;


@Component
@Slf4j
public class UcUserFacadePlus {

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private UcUserSourceFacade ucUserSourceFacade;

    @Autowired
    private IBsUserInfoDao bsUserInfoDao;

    @Resource
    private ActivityProjectManageFacade activityProjectManageFacade;

    @Resource
    private ActivityProjectPatientFacade activityProjectPatientFacade;

    @Resource
    private IUserFeignClient userFeignClient;

    public BsUserInfoVO selectBDByDoctorId(Long doctorId) {
        BsUserInfoVO bsUserInfoVO = null;
        log.info("通过doctorId查询绑定bd信息,doctorId:{}", doctorId);
        try {
            Result<BsUserInfoVO> response = ucUserFacade.selectBDByOldDoctorId(doctorId);
            if (response.isSuccess()) {
                return response.getData();
            }
            log.warn("通过doctorId查询绑定bd信息异常response:{}", response);
        } catch (Exception e) {
            log.error("通过doctorId查询绑定bd信息异常", e);
        }
        return bsUserInfoVO;
    }

    /**
     * 获取项目详情接口
     *
     * @param projectId 项目ID
     * @return
     */
    public ActivityManageInfoResponse getProjectDetail(Long projectId) {
        try {
            ActivityManageInfoRequest activityManageInfoRequest = new ActivityManageInfoRequest();
            activityManageInfoRequest.setProjectId(projectId);
            Result<ActivityManageInfoResponse> response = activityProjectManageFacade.getProjectStatus(activityManageInfoRequest);
            if (response.isSuccess()) {
                return response.getData();
            }
            log.error("获取项目详情异常,projectId:{}", projectId);
        } catch (Exception e) {
            log.error("获取项目详情异常,projectId:{}", projectId, e);
        }
        return null;
    }

    /**
     * 获取医生绑定项目详情
     *
     * @return
     */
    public List<ActivityManageInfoResponse> getJoinProjectList(Integer role, Long ucUserId) {
        try {
            Result<List<ActivityManageInfoResponse>> response = activityProjectManageFacade.getJoinProjectList(role, ucUserId);
            if (response.isSuccess()) {
                return response.getData();
            }
            log.error("获取医生绑定项目详情异常,role:{},ucUserId:{}", role, ucUserId);
        } catch (Exception e) {
            log.error("获取医生绑定项目详情异常", e);
        }
        return Lists.newArrayList();
    }

    /**
     * 根据项目ID集合查询项目详情
     *
     * @param projectIds
     * @return
     */
    public List<ActivityManageInfoResponse> getProjectList(List<Long> projectIds) {
        try {
            Result<List<ActivityManageInfoResponse>> response = activityProjectManageFacade.getProjectList(projectIds);
            if (response.isSuccess()) {
                return response.getData();
            }
            log.error("获取项目详情列表异常");
        } catch (Exception e) {
            log.error("获取项目详情列表异常", e);
        }
        return null;
    }

    /**
     * 保存医生来源
     */
    public void saveUserSourceInfo(Long repId, Long ucUserId, String projectCode) {
        try {
            UcUserSourceInfoDTO userSourceInfo = new UcUserSourceInfoDTO();

            BsUserInfo bsUserInfo = bsUserInfoDao.get(repId);
            userSourceInfo.setSource(UcUserSourceEnum.WORKING_WOMEN_SOURCE.getValue());
            userSourceInfo.setInviteeId(ucUserId);
            userSourceInfo.setInviterId(bsUserInfo.getUcUserId());
            userSourceInfo.setInviteeAccountType(AccountTypeEnum.DOCTOR.getValue());
            userSourceInfo.setInviterAccountType(AccountTypeEnum.ASSISTANT.getValue());
            userSourceInfo.setRemarks(projectCode);
            Result<Void> response = ucUserSourceFacade.saveUserSourceInfo(userSourceInfo);
            if (response.isSuccess()) {
                return;
            }
            log.error("保存医生来源异常");
        } catch (Exception e) {
            log.error("保存医生来源异常", e);
        }
    }

    /**
     * 绑定医生
     */
    public void mindBodyBindDoctor(ActivityJoinRequest activityJoinRequest) {
        if (Objects.isNull(activityJoinRequest)){
            return;
        }
        try {
            Result<Void> response = activityProjectPatientFacade.mindBodyBindDoctor(activityJoinRequest);
            if (response.isSuccess()) {
                return;
            }
            log.error("绑定医生异常");
        } catch (Exception e) {
            log.error("绑定医生异常", e);
        }
    }

    /**
     * 获取项目信息
     */
    public ActivityManageInfoResponse getByCode(String projectCode) {
        try {
            Result<ActivityManageInfoResponse> response = activityProjectManageFacade.getByCode(projectCode);
            if (!response.isSuccess() || Objects.isNull(response.getData())) {
                log.error("获取项目失败：{}", projectCode);
                return null;
            }
            return response.getData();
        } catch (Exception e) {
            log.error("获取项目失败", e);
            return null;
        }
    }

    public List<ThirdPartyUserStatusVO> queryUserStatusByPhone(String phone) {
        log.info("根据电话查询三方回调医生注册/审核信息, phone:{}", phone);
        try {
            Result<List<ThirdPartyUserStatusVO>> result = userFeignClient.queryUserStatusByPhone(phone);
            log.info("根据电话查询三方回调医生注册/审核信息返回参数, phone:{}, result:{}", phone, result);
            if (ObjectUtil.isNull(result) || !result.isSuccess() || ObjectUtil.isNull(result.getData())) {
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("根据电话查询三方回调医生注册/审核信息报错，e:", e);
            return null;
        }
    }

    public ProjectManagerInfoVO projectManagerInfos(ActivityProjectPatientDTO request) {
        log.info("查询项目管理员 request:{}", JSONObject.toJSONString(request));
        try {
            Result<ProjectManagerInfoVO> projectManagerInfoVOResult = activityProjectManageFacade.projectManagerInfos(request);
            log.info("查询项目管理员 response:{}", JSONObject.toJSONString(projectManagerInfoVOResult));
            return Optional.ofNullable(projectManagerInfoVOResult).map(Result::getData).orElse(null);
        } catch (Exception e) {
            log.error("查询项目管理员", e);
            return null;
        }
    }

    public ActivityProjectDoctorInfoVO projectDoctorInfos(ActivityProjectPatientDTO request) {
        log.info("查询项目医生信息 request:{}", JSONObject.toJSONString(request));
        try {
            Result<ActivityProjectDoctorInfoVO> activityProjectDoctorInfoVOResult = activityProjectPatientFacade.projectDoctorInfos(request);
            log.info("查询项目医生信息 response:{}", JSONObject.toJSONString(activityProjectDoctorInfoVOResult));
            return Optional.ofNullable(activityProjectDoctorInfoVOResult).map(Result::getData).orElse(null);
        } catch (Exception e) {
            log.error("查询项目医生信息", e);
            return null;
        }
    }

    /**
     * 获取医患加入项目标签信息
     *
     * @param ucIdList
     * @return
     */
    public Map<Long, Map<Long, UserJoinProjectInfoVO>> getDoctorPatientProjectLabelInfo(Map<Long, List<Long>> ucIdList) {
        try {
            Result<Map<Long, Map<Long, UserJoinProjectInfoVO>>> response = activityProjectPatientFacade.getDoctorPatientProjectLabelInfo(ucIdList);
            if (response.isSuccess() && ObjectUtil.isNotNull(response.getData())) {
                return response.getData();
            } else {
                log.error("[USER服务调用异常:activityProjectPatientFacade-getDoctorPatientProjectLabelInfo] response:{}", JSONUtil.toJsonStr(response));
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:activityProjectPatientFacade-getDoctorPatientProjectLabelInfo] request:{}", ucIdList, e);
        }
        return Maps.newHashMap();
    }
}
