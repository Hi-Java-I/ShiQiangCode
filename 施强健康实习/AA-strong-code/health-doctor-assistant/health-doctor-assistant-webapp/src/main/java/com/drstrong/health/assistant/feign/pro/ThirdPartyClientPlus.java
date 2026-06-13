package com.drstrong.health.assistant.feign.pro;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.followup.FollowupOrgConfigRequest;
import com.drstrong.health.common.response.hospital.followup.FollowupOrgConfigResponse;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.ProjectRewardInfoRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.response.HuiYiDaoModel;
import com.drstrong.health.third.party.model.followup.request.HospitalFollowupPlanCardRequest;
import com.drstrong.health.third.party.model.followup.request.HospitalFollowupPlanDetailCompleteRequest;
import com.drstrong.health.third.party.model.followup.request.HospitalFollowupWorkOrderRequest;
import com.drstrong.health.third.party.model.followup.request.OrgConfigRequest;
import com.drstrong.health.third.party.model.followup.response.HospitalFollowupWorkOrderResponse;
import com.drstrong.health.third.party.model.followup.response.OrgConfigByValueResponse;
import com.drstrong.health.third.party.model.push.getui.request.SingleCidRequest;
import com.drstrong.health.third.party.remote.api.digitalmarketing.common.DigitalMarketingRemoteApi;
import com.drstrong.health.third.party.remote.api.followup.HospitalFollowupPlanRemoteApi;
import com.drstrong.health.third.party.remote.api.push.getui.GeTuiPushRemoteApi;
import com.drstrong.health.user.vo.activity.PatientFollowupSevenDayQueryVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @Author Zan
 * @Create 2025/4/8 11:39
 * @ClassName: ThirdPartyClientPlus
 * @Description : 三方服务Plus
 */
@Component
@Slf4j
public class ThirdPartyClientPlus {

    @Resource
    private DigitalMarketingRemoteApi digitalMarketingRemoteApi;

    @Resource
    private HospitalFollowupPlanRemoteApi hospitalFollowupPlanRemoteApi;

    @Resource
    private GeTuiPushRemoteApi geTuiPushRemoteApi;

    /**
     * 慧医道——用户项目奖励待领取信息获取
     *
     * @param projectRewardInfoRequest
     * @return
     */
    public HuiYiDaoModel projectRewardInfo(ProjectRewardInfoRequest projectRewardInfoRequest) {
        try {
            log.info("慧医道——用户项目奖励待领取信息获取 入参 projectRewardInfoRequest:{}", projectRewardInfoRequest);
            Result<HuiYiDaoModel> result = digitalMarketingRemoteApi.projectRewardInfo(projectRewardInfoRequest);
            log.info("慧医道——用户项目奖励待领取信息获取 result:{}", result);
            if (ObjectUtil.isNotNull(result) && result.isSuccess() && ObjectUtil.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("慧医道——用户项目奖励待领取信息获取调用异常, e:", e);
            return null;
        }
    }

    /**
     * 调用三方个推通知接口
     *
     * @param singleCidRequest
     */
    public void singleCid(SingleCidRequest singleCidRequest) {
        try {
            log.info("调用三方个推通知接口 singleCidRequest:{}", JSON.toJSONString(singleCidRequest));
            Result<Void> result = geTuiPushRemoteApi.singleCid(singleCidRequest);
            log.info("调用三方个推通知接口 result:{}", result);
        } catch (Exception e) {
            log.error("三方个推通知接口调用异常,e:", e);
        }
    }

    /**
     * @Description 查询三方随访任务
     * @Date 2025/6/25
     * @param request
     * @return java.util.List<com.drstrong.health.third.party.model.followup.response.HospitalFollowupWorkOrderResponse>
    **/
    public List<HospitalFollowupWorkOrderResponse> getPlanDetailListByPlannedExecutionTime(HospitalFollowupWorkOrderRequest request){
        try {
            log.info("查询三方随访任务 入参 request:{}", request);
            cn.strong.common.base.Result<List<HospitalFollowupWorkOrderResponse>> listResult = hospitalFollowupPlanRemoteApi.getPlanDetailListByPlannedExecutionTime(request);
            if (ObjectUtil.isNotNull(listResult) && Boolean.TRUE.equals(listResult.getSuccess()) && CollectionUtils.isNotEmpty(listResult.getData())) {
                return listResult.getData();
            }
            return new ArrayList<>();
        }catch (Exception e){
            log.error("查询三方随访任务调用异常, e:", e);
            return new ArrayList<>();
        }
    }

    /**
     * @Description 查询三方随访任务详情
     * @Date 2025/6/25
     * @param id
     **/
    public HospitalFollowupWorkOrderResponse getPlanDetailById(Long id){
        try {
            log.info("根据id查询三方随访任务详情入参 id:{}", id);
            cn.strong.common.base.Result<HospitalFollowupWorkOrderResponse> listResult = hospitalFollowupPlanRemoteApi.getPlanDetailById(id);
            if (ObjectUtil.isNotNull(listResult) && Boolean.TRUE.equals(listResult.getSuccess()) && Objects.nonNull(listResult.getData())) {
                return listResult.getData();
            }
            return null;
        }catch (Exception e){
            log.error("查询三方随访任务调用异常, e:", e);
            return null;
        }
    }

    public List<HospitalFollowupWorkOrderResponse> getPlanDetailListForPlanCard(HospitalFollowupPlanCardRequest queryDTO) {
        try {
            log.info("疗效卡片发放三方查询随访任务 queryDTO:{}", queryDTO);
            cn.strong.common.base.Result<List<HospitalFollowupWorkOrderResponse>> listResult = hospitalFollowupPlanRemoteApi.getPlanDetailListForPlanCard(queryDTO);
            if (ObjectUtil.isNotNull(listResult) && Boolean.TRUE.equals(listResult.getSuccess()) && CollectionUtils.isNotEmpty(listResult.getData())) {
                return listResult.getData();
            }
            return new ArrayList<>();
        }catch (Exception e){
            log.error("疗效卡片发放三方查询随访任务三方随访任务调用异常, e:", e);
            return new ArrayList<>();
        }
    }

    public List<FollowupOrgConfigResponse> getOrgConfig(FollowupOrgConfigRequest request) {
        try {
            cn.strong.common.base.Result<List<FollowupOrgConfigResponse>> result = hospitalFollowupPlanRemoteApi.getOrgConfig(request);
            if (result.getSuccess()) {
                return result.getData();
            }
            log.error("查询随访系统机构配置异常getOrgConfig，result：{} request：{} ", JSONObject.toJSONString(result), request);
        } catch (Exception e) {
            log.error("[查询随访系统机构配置异常getOrgConfig,request：{}]", JSONObject.toJSONString(request), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public OrgConfigByValueResponse getOrgConfigByValue(OrgConfigRequest request) {
        try {
            cn.strong.common.base.Result<OrgConfigByValueResponse> result = hospitalFollowupPlanRemoteApi.getOrgConfigByValue(request);
            if (result.getSuccess()) {
                return result.getData();
            }
            log.error("查询随访管理员账号异常getOrgConfig，result：{} request：{} ", JSONObject.toJSONString(result), request);
        } catch (Exception e) {
            log.error("[查询随访管理员账号异常getOrgConfig,request：{}]", JSONObject.toJSONString(request), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public Boolean multiCompletePlanDetailByPatientInpInfos(HospitalFollowupPlanDetailCompleteRequest request) {
        try {
            cn.strong.common.base.Result<Boolean> result = hospitalFollowupPlanRemoteApi.multiCompletePlanDetailByPatientInpInfos(request);
            if (result.getSuccess()) {
                return result.getData();
            }
            log.error("查询随访系统机构配置异常getOrgConfig，result：{} request：{} ", JSONObject.toJSONString(result), request);
        } catch (Exception e) {
            log.error("[查询随访系统机构配置异常getOrgConfig,request：{}]", JSONObject.toJSONString(request), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }
}
