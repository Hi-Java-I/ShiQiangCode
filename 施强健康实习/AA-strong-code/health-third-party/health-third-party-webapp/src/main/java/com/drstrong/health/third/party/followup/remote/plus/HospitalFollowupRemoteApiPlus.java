package com.drstrong.health.third.party.followup.remote.plus;

import cn.strong.common.base.Result;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.request.followup.FollowupOrgConfigRequest;
import com.drstrong.health.common.response.hospital.followup.FollowupOrgConfigResponse;
import com.drstrong.health.common.response.hospital.followup.PatientFollowupPlanDetailInfoResponse;
import com.drstrong.health.third.party.followup.remote.HospitalInfohubRemoteApi;
import com.drstrong.health.third.party.model.followup.request.*;
import com.drstrong.health.third.party.model.followup.response.AdminUserResponse;
import com.drstrong.health.third.party.model.followup.response.HospitalFollowupWorkOrderResponse;
import com.drstrong.health.third.party.followup.remote.HospitalFollowupRemoteApi;
import com.drstrong.health.third.party.model.followup.response.OrgConfigByValueResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @ClassName HospitalFollowupRemoteApiPlus
 * @Description
 * @Author xuchenkang
 * @Date 2025/6/24 12:02
 */
@Component
@Slf4j
public class HospitalFollowupRemoteApiPlus {

    @Resource
    private HospitalFollowupRemoteApi hospitalFollowupRemoteApi;

    @Resource
    private HospitalInfohubRemoteApi hospitalInfohubRemoteApi;

    public Result<List<HospitalFollowupWorkOrderResponse>> getPlanDetailListByPlannedExecutionTime(HospitalFollowupWorkOrderRequest request) {
        try {
            log.info("查询三方随访任务入参:{}", request);
            return hospitalFollowupRemoteApi.getPlanDetailListByPlannedExecutionTime(request);
        } catch (Exception e) {
            log.error("invoke getPlanDetailListByPlannedExecutionTime() an error occurred!", e);
            throw new BusinessException("查询三方随访任务异常");
        }
    }

    public Result<HospitalFollowupWorkOrderResponse> getPlanDetailByIdAndStatus(HospitalFollowupStatusRequest request) {
        try {
            log.info("根据状态查询三方随访任务入参:{}", request);
            return hospitalFollowupRemoteApi.getPlanDetailByIdAndStatus(request);
        } catch (Exception e) {
            log.error("invoke getPlanDetailByIdAndStatus() an error occurred!", e);
            throw new BusinessException("根据状态查询三方随访任务异常");
        }
    }

    public Result<List<FollowupOrgConfigResponse>> getOrgConfig(FollowupOrgConfigRequest request) {
        try {
            Result<List<FollowupOrgConfigResponse>> result = hospitalInfohubRemoteApi.getOrgConfig(request);
            if (result.getSuccess()) {
                return result;
            }
            log.error("查询随访系统机构配置异常getOrgConfig，result：{} request：{} ", JSONObject.toJSONString(result), request);
        } catch (Exception e) {
            log.error("[查询随访系统机构配置异常getOrgConfig,request：{}]", JSONObject.toJSONString(request), e);
            throw new BusinessException("查询三方随访服务异常");
        }
        throw new BusinessException("查询三方随访服务异常");
    }

    public Result<AdminUserResponse> getAdminUserByOrg(Long orgId) {
        try {
            Result<AdminUserResponse> result = hospitalInfohubRemoteApi.getAdminUserByOrg(orgId);
            if (result.getSuccess()) {
                return result;
            }
            log.error("查询管理员账号异常getOrgConfig，result：{} request：{} ", JSONObject.toJSONString(result), orgId);
        } catch (Exception e) {
            log.error("[查询管理员账号异常getOrgConfig,request：{}]", JSONObject.toJSONString(orgId), e);
            throw new BusinessException("查询三方随访服务异常");
        }
        throw new BusinessException("查询三方随访服务异常");
    }

    public Result<HospitalFollowupWorkOrderResponse> getPlanDetailById(Long id) {
        try {
            log.info("根据id查询随访详情入参:{}", id);
            return hospitalFollowupRemoteApi.getPlanDetailById(id);
        } catch (Exception e) {
            log.error("invoke getPlanDetailById() an error occurred!", e);
            throw new BusinessException("根据id查询三方随访详情任务异常");
        }
    }

    public Result<List<HospitalFollowupWorkOrderResponse>> getPlanDetailListForPlanCard(HospitalFollowupPlanCardRequest request) {
        try {
            log.info("疗效查询随访任务三方查询入参:{}", request);
            return hospitalFollowupRemoteApi.getPlanDetailListForPlanCard(request);
        } catch (Exception e) {
            log.error("invoke getPlanDetailListForPlanCard() an error occurred!", e);
            throw new BusinessException("疗效查询随访任务三方查询异常");
        }
    }

    public Result<Boolean> multiCompletePlanDetailByPatientInpInfos(HospitalFollowupPlanDetailCompleteRequest request) {
        try {
            log.info("完成随访任务三方入参:{}", request);
            return hospitalFollowupRemoteApi.multiCompletePlanDetailByPatientInpInfos(request);
        } catch (Exception e) {
            log.error("invoke multiCompletePlanDetailByPatientInpInfos() an error occurred!", e);
            throw new BusinessException("完成随访任务三方异常");
        }
    }

    public Result<PatientFollowupPlanDetailInfoResponse> getPatientPlanDetail(Long patientfollowPlanDetailId) {
        try {
            log.info("获取随访阶段信息入参:{}", patientfollowPlanDetailId);
            return hospitalFollowupRemoteApi.getPatientPlanDetail(patientfollowPlanDetailId);
        } catch (Exception e) {
            log.error("invoke getPatientPlanDetail() an error occurred!", e);
            throw new BusinessException("获取随访阶段信息异常");
        }
    }
}
