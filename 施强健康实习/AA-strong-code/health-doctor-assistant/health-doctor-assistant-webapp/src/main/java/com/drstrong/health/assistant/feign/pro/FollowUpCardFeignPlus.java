package com.drstrong.health.assistant.feign.pro;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.feign.IFollowFeignClient;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.followup.FollowUpPlanCardDetailVO;
import com.drstrong.health.common.followup.FollowUpPlanCardUpdateVO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.followup.model.dto.FollowUpPlanFlowDTO;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.dto.FollowupPlanCardQueryDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @ClassName FollowUpCardFeignPlus
 * @Description
 * @Author xuchenkang
 * @Date 2024/10/18 10:40
 */
@Component
@Slf4j
public class FollowUpCardFeignPlus {
    @Resource
    private IFollowFeignClient followFeignClient;


    public FollowUpPlanCardDetailVO getFollowupPlanCardDetail(Long follUpCardId) {
        try {
            CommonResponse<FollowUpPlanCardDetailVO> result = followFeignClient.getFollowupPlanCardDetail(follUpCardId);

            if (Objects.nonNull(result)&&result.isSuccess()&&Objects.nonNull(result.getData())) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[followup服务调用异常:getFollowupPlanCardDetail]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }


    public void saveNextFollowUpPlanCard(Long followUpPlanCardId, Date cardSendTime) {
        try {
            CommonResponse<Void> result = followFeignClient.saveNextFollowUpPlanCard(followUpPlanCardId, cardSendTime);
            if (Objects.nonNull(result) && result.isSuccess()) {
                return;
            } else {
                log.error("[followup服务调用失败:saveNextFollowUpPlanCard]", JSONObject.toJSONString(result));
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[followup服务调用异常:saveNextFollowUpPlanCard]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void updateFollowupPlanCardStatus(FollowUpPlanCardUpdateVO followUpPlanCardUpdateVO) {
        try {
            CommonResponse<Void> result = followFeignClient.updateFollowupPlanCardStatus(followUpPlanCardUpdateVO);
            if (Objects.nonNull(result) && result.isSuccess()) {
                return;
            } else {
                log.error("[followup服务调用失败:updateFollowupPlanCardStatus]", JSONObject.toJSONString(result));
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[followup服务调用异常:saveNextFollowUpPlanCard]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<FollowUpPlanCardDetailVO> getFollowupPlanCardListByDateAndDoctors(LocalDateTime localDate,List<Long> ucDoctorIds,Integer cardType) {
        try {
            CommonResponse<List<FollowUpPlanCardDetailVO>> result = followFeignClient.getFollowupPlanCardListByDateAndDoctors(localDate, ucDoctorIds, cardType);
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[followup服务调用失败:getFollowupPlanCardListByDateAndDoctors]", JSONObject.toJSONString(result));
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[followup服务调用异常:getFollowupPlanCardListByDateAndDoctors]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<FollowUpPlanCardDetailVO> getFollowupPlanCardByIdList(List<Long> follUpCardId) {
        try {
            CommonResponse<List<FollowUpPlanCardDetailVO>> result = followFeignClient.getFollowupPlanCardByIdList(follUpCardId);

            if (Objects.nonNull(result)&&result.isSuccess()&&Objects.nonNull(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[followup服务调用异常:getFollowupPlanCardDetail]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<FollowUpPlanCardDetailVO> getFollowupPlanCardListByMedicationScheduleId(Long medicationScheduleId) {
        try {
            CommonResponse<List<FollowUpPlanCardDetailVO>> result = followFeignClient.getFollowupPlanCardListByMedicationScheduleId(medicationScheduleId);
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[followup服务调用失败:getFollowupPlanCardListByDateAndDoctors]", JSONObject.toJSONString(result));
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[followup服务调用异常:getFollowupPlanCardListByDateAndDoctors]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Map<Long,Date> queryFlowPlanCardInvalidTime(FollowupPlanCardQueryDTO followupPlanCardQueryDTO) {
        try {
            log.error("[followup服务获取卡片失效时间:queryFlowPlanCardInvalidTime]入参followupPlanCardQueryDTO：{}", JSON.toJSONString(followupPlanCardQueryDTO));
            CommonResponse<Map<Long,Date>> result = followFeignClient.queryFlowPlanCardInvalidTime(followupPlanCardQueryDTO);
            log.error("[followup服务获取卡片失效时间:result]返参result：{}", JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[followup服务调用异常:getFollowupPlanCardListByDateAndDoctors]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }
}
