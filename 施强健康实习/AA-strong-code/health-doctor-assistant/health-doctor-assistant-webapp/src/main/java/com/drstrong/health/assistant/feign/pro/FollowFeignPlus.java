package com.drstrong.health.assistant.feign.pro;

import com.drstrong.health.common.dto.recommend.PrescriptionEffectivenessDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PrescriptionEffectivenessRequest;
import com.drstrong.health.followup.model.dto.FollowPlanPlanCardDTO;
import com.drstrong.health.followup.model.dto.FollowUpPlanDTO;
import com.drstrong.health.followup.model.dto.FollowUpPlanFlowDTO;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.dto.FollowupPlanBySerialNumsDTO;
import com.drstrong.health.followup.remote.domain.dto.FollowupPlanCardInvalidDTO;
import com.drstrong.health.followup.remote.domain.vo.FollowupPlanBySerialNumsVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
@Slf4j
public class FollowFeignPlus {

    @Resource
    private FollowupServiceApi followupServiceApi;


    public List<FollowUpPlanFlowDTO>selectFollowUpPlanFlowDTOByIdList(List<Long> followUpPlanFlowIdList) {
        try {
            Result<List<FollowUpPlanFlowDTO>> result = followupServiceApi.selectFollowUpPlanFlowDTOByIdList(followUpPlanFlowIdList);
            if (result != null && Objects.equals(result.getCode(), "0") && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[followup服务调用异常:selectFollowUpPlanFlowDTOByIdList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<FollowUpPlanDTO>selectByOfflineCaseIdList(List<String> offlineCaseIdList) {
        try {
            CommonResponse<List<FollowUpPlanDTO>> result = followupServiceApi.selectByOfflineCaseIdList(offlineCaseIdList);
            if (result != null && Objects.equals(result.getCode(), 0) && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[followup服务调用异常:selectFollowUpPlanFlowDTOByIdList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }


    public List<FollowupPlanBySerialNumsVO> getPlanIdsBySerialNumbers(FollowupPlanBySerialNumsDTO followupPlanBySerialNumsDTO) {
        try {
            CommonResponse<List<FollowupPlanBySerialNumsVO>> result = followupServiceApi.getPlanIdsBySerialNumbers(followupPlanBySerialNumsDTO);
            if (result != null && Objects.equals(result.getCode(), 0) && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[followup服务调用异常:getPlanIdsBySerialNumbers]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<FollowPlanPlanCardDTO> dealCurativeEffectCardInvalid(FollowupPlanCardInvalidDTO followupPlanCardInvalidDTO) {
        try {
            Result<List<FollowPlanPlanCardDTO>> result = followupServiceApi.dealCurativeEffectCardInvalid(followupPlanCardInvalidDTO);
            if (result != null && Objects.equals(result.getCode(), "0") && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[followup服务调用异常:dealCurativeEffectCardInvalid]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

}
