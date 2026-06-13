package com.drstrong.health.third.party.followup.service.impl;

import cn.strong.common.base.Result;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.request.followup.FollowupOrgConfigRequest;
import com.drstrong.health.common.response.hospital.followup.FollowupOrgConfigResponse;
import com.drstrong.health.common.response.hospital.followup.PatientFollowupPlanDetailInfoResponse;
import com.drstrong.health.third.party.followup.remote.plus.HospitalFollowupRemoteApiPlus;
import com.drstrong.health.third.party.model.followup.request.*;
import com.drstrong.health.third.party.model.followup.response.AdminUserResponse;
import com.drstrong.health.third.party.model.followup.response.HospitalFollowupWorkOrderResponse;
import com.drstrong.health.third.party.followup.service.IHospitalFollowupService;
import com.drstrong.health.third.party.model.followup.response.OrgConfigByValueResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @ClassName HospitalFollowupServiceImpl
 * @Description
 * @Author xuchenkang
 * @Date 2025/6/24 20:31
 */
@Service
@Slf4j
public class HospitalFollowupServiceImpl implements IHospitalFollowupService {
    @Resource
    private HospitalFollowupRemoteApiPlus hospitalFollowupRemoteApiPlus;

    @Override
    public Result<List<HospitalFollowupWorkOrderResponse>> getPlanDetailListByPlannedExecutionTime(HospitalFollowupWorkOrderRequest request) {
        try {
            return hospitalFollowupRemoteApiPlus.getPlanDetailListByPlannedExecutionTime(request);
        }catch (Exception e){
            log.error("查询三方随访任务失败request:{}", request, e);
            throw new BusinessException("查询三方随访任务异常");
        }
    }

    @Override
    public Result<HospitalFollowupWorkOrderResponse> getPlanDetailByIdAndStatus(HospitalFollowupStatusRequest request) {
        try {
            return hospitalFollowupRemoteApiPlus.getPlanDetailByIdAndStatus(request);
        } catch (Exception e) {
            log.error("根据状态查询三方随访任务失败request:{}", request, e);
            throw new BusinessException("根据状态查询三方随访任务异常");
        }
    }

    @Override
    public Result<List<FollowupOrgConfigResponse>> getOrgConfig(FollowupOrgConfigRequest request) {
        try {
            return hospitalFollowupRemoteApiPlus.getOrgConfig(request);
        } catch (Exception e) {
            log.error("查询机构配置信息:{}", request, e);
            throw new BusinessException("查询三方随访服务异常");
        }
    }

    @Override
    public Result<AdminUserResponse> getAdminUserByOrg(Long orgId) {
        try {
            return hospitalFollowupRemoteApiPlus.getAdminUserByOrg(orgId);
        } catch (Exception e) {
            log.error("查询管理员账号信息:{}", orgId, e);
            throw new BusinessException("查询三方随访服务异常");
        }
    }

    @Override
    public Result<HospitalFollowupWorkOrderResponse> getPlanDetailById(Long id) {
        try {
            return hospitalFollowupRemoteApiPlus.getPlanDetailById(id);
        } catch (Exception e) {
            log.error("根据id查询随访详情失败:{}", id, e);
            throw new BusinessException("根据id查询随访详情三方服务异常");
        }
    }

    @Override
    public Result<List<HospitalFollowupWorkOrderResponse>> getPlanDetailListForPlanCard(HospitalFollowupPlanCardRequest request) {
        try {
            return hospitalFollowupRemoteApiPlus.getPlanDetailListForPlanCard(request);
        } catch (Exception e) {
            log.error("疗效任务三方随访查询失败:{}", request, e);
            throw new BusinessException("疗效任务三方随访查询服务异常");
        }
    }

    @Override
    public Result<Boolean> multiCompletePlanDetailByPatientInpInfos(HospitalFollowupPlanDetailCompleteRequest request) {
        try {
            return hospitalFollowupRemoteApiPlus.multiCompletePlanDetailByPatientInpInfos(request);
        } catch (Exception e) {
            log.error("完成随访任务三方失败:{}", request, e);
            throw new BusinessException("完成随访任务三方服务异常");
        }
    }

    @Override
    public Result<PatientFollowupPlanDetailInfoResponse> getPatientPlanDetail(Long patientfollowPlanDetailId) {
        try {
            return hospitalFollowupRemoteApiPlus.getPatientPlanDetail(patientfollowPlanDetailId);
        } catch (Exception e) {
            log.error("获取随访阶段信息失败:{}", patientfollowPlanDetailId, e);
            throw new BusinessException("获取随访阶段信息服务异常");
        }
    }
}
