package com.drstrong.health.im.remote;


import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.*;
import com.drstrong.health.user.dto.response.HospitalResponse;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.UserJoinProjectInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorTeamPatientInfoVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2024/07/15
 */
@Component
@Slf4j
public class UserRemoteApiPlus {

    @Resource
    private LeTaoUserFacade leTaoUserFacade;

    @Resource
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private DoctorFacade doctorFacade;

    @Resource
    private HospitalFacade hospitalFacade;

    @Resource
    private ActivityProjectManageFacade activityProjectManageFacade;

    @Resource
    private ActivityProjectPatientFacade activityProjectPatientFacade;

    public List<ActivityManageInfoResponse> getProjectList(List<Long> projectIds) {
        log.info("根据ID获取项目信息,param:{}", JSONUtil.toJsonStr(projectIds));
        try {
            Result<List<ActivityManageInfoResponse>> result = activityProjectManageFacade.getProjectList(projectIds);
            if (result.isSuccess() && ObjectUtil.isNotNull(result.getData())) {
                return result.getData();
            } else {
                log.error("根据ID获取项目信息,result:{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("根据ID获取项目信息", e);
        }
        return Lists.newArrayList();
    }

    public List<DoctorTeamPatientInfoVO> queryDoctorTeamPatientInfoByIds(List<Long> ids) {
        log.info("根据ID获取医生团队绑定记录,param:{}", JSONUtil.toJsonStr(ids));
        try {
            Result<List<DoctorTeamPatientInfoVO>> result = doctorFacade.queryDoctorTeamPatientInfoByIds(ids);
            if (result.isSuccess() && ObjectUtil.isNotNull(result.getData())) {
                return result.getData();
            } else {
                log.error("根据ID获取医生团队绑定记录异常,result:{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("根据ID获取医生团队绑定记录", e);
        }
        return Lists.newArrayList();
    }

    public Map<String, Long> mapUserIdsByStaffList(List<String> erpIdList) {
        log.info("调用LeTaoUserFacade批量获取乐桃用户ID,param:{}", JSONUtil.toJsonStr(erpIdList));
        try {
            Result<Map<String, Long>> result = leTaoUserFacade.mapUserIdsByStaffList(erpIdList);
            if (result.isSuccess() && ObjectUtil.isNotNull(result.getData())) {
                return result.getData();
            } else {
                log.error("调用LeTaoUserFacade批量获取乐桃用户ID异常,result:{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("调用LeTaoUserFacade批量获取乐桃用户ID异常", e);
        }
        return MapUtil.empty();
    }

    public BsUserInfoVO selectBdByUcUserId(Long ucUserId) {
        log.info("通过ucUserId查询bd信息,ucUserId:{}", ucUserId);
        BsUserInfoVO bsUserInfoVO = null;
        try {
            Result<BsUserInfoVO> response = ucUserFacade.selectByUcUserId(ucUserId);
            if (response.isSuccess() && ObjectUtil.isNotNull(response.getData())) {
                bsUserInfoVO = response.getData();
            } else {
                log.error("[USER服务调用异常:ucUserFacade-selectByUcUserId] response:{}", JSONUtil.toJsonStr(response));
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:ucUserFacade-selectByUcUserId] request:{}", ucUserId, e);
        }
        return bsUserInfoVO;
    }

    public List<SimpleUcUserVO> getUcUserInfoByIdsPost(List<Long> ucUserIds) {
        log.info("通过ucUserIds批量查询用户信息,ucUserIds:{}", ucUserIds);
        try {
            Result<List<SimpleUcUserVO>> response = ucUserFacade.getUcUserInfoByIdsPost(ucUserIds);
            if (response.isSuccess() && ObjectUtil.isNotNull(response.getData())) {
                return response.getData();
            } else {
                log.error("[USER服务调用异常:ucUserFacade-getUcUserInfoByIdsPost] response:{}", JSONUtil.toJsonStr(response));
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:ucUserFacade-getUcUserInfoByIdsPost] request:{}", ucUserIds, e);
        }
        return Lists.newArrayList();
    }

    public DaDoctorAssistantVO selectDAByUcUserId(Long ucUserId) {
        log.info("通过ucUserId查询健管信息,ucUserId:{}", ucUserId);
        DaDoctorAssistantVO daDoctorAssistantVO = null;
        try {
            Result<DaDoctorAssistantVO> response = daDoctorAssistantFacade.selectByUcUserId(ucUserId);
            if (response.isSuccess() && ObjectUtil.isNotNull(response.getData())) {
                daDoctorAssistantVO = response.getData();
            } else {
                log.error("[USER服务调用异常:daDoctorAssistantFacade-selectByUcUserId] response:{}", JSONUtil.toJsonStr(response));
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:daDoctorAssistantFacade-selectByUcUserId] request:{}", ucUserId, e);
        }
        return daDoctorAssistantVO;
    }

    public List<HospitalResponse> selectByIds(List<Integer> ids) {
        try {
            Result<List<HospitalResponse>> response = hospitalFacade.selectByIds(ids);
            if (response.isSuccess() && ObjectUtil.isNotNull(response.getData())) {
                return response.getData();
            } else {
                log.error("[USER服务调用异常:hospitalFacade-selectByIds] response:{}", JSONUtil.toJsonStr(response));
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:hospitalFacade-selectByIds] request:{}", ids, e);
        }
        return new ArrayList<>();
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
