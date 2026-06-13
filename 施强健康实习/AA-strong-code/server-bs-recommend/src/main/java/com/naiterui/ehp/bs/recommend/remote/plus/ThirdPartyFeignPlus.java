package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.strong.common.base.Result;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.request.followup.FollowupOrgConfigRequest;
import com.drstrong.health.common.response.hospital.followup.FollowupOrgConfigResponse;
import com.drstrong.health.third.party.remote.api.followup.HospitalFollowupPlanRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/7/1 17:05
 */
@Component
@Slf4j
public class ThirdPartyFeignPlus {
    @Resource
    private HospitalFollowupPlanRemoteApi hospitalFollowupPlanRemoteApi;

    public List<FollowupOrgConfigResponse> getOrgConfig(FollowupOrgConfigRequest request) {
        try {
            Result<List<FollowupOrgConfigResponse>> result = hospitalFollowupPlanRemoteApi.getOrgConfig(request);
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
