package com.drstrong.health.assistant.feign;


import com.drstrong.health.assistant.model.response.DiseaseVO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.followup.FollowUpPlanCardDetailVO;
import com.drstrong.health.common.followup.FollowUpPlanCardUpdateVO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.mq.FollowupPlanToBeConfirmedMqMsg;
import com.drstrong.health.followup.remote.domain.dto.FollowupPlanCardQueryDTO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author liping
 * @since 2022/5/30
 */
@FeignClient(name = ServiceNameConstants.FOLLOWUP,path = "/inner/followup")
public interface IFollowFeignClient {


    /**
     * 根据患者ID查询有效随访计划
     */
    @GetMapping("/flow/getEffectiveFollowUpPlanCountByUcPatientId")
    @ApiOperation(value = "根据患者ID查询有效随访计划", httpMethod = "GET")
    CommonResponse<Integer> getEffectiveFollowUpPlanCountByUcPatientId(@RequestParam("ucPatientId") Long ucPatientId);


    /**
     * 根据随访计划ID查询随访状态
     */
    @GetMapping("/flow/getStatusById")
    @ApiOperation(value = "根据随访计划ID查询随访状态", httpMethod = "GET")
    CommonResponse<Integer> getStatusById(@RequestParam("follUpPlanId") Long follUpPlanId);


    /**
     * 查询就医记录详情
     * @param followupPlanToBeConfirmedMqMsg
     */
    @PostMapping("/sendEfficacyTracking")
    ResponseVO<DiseaseVO> sendEfficacyTracking(@RequestBody FollowupPlanToBeConfirmedMqMsg followupPlanToBeConfirmedMqMsg) throws BusinessException;

    /**
     * 查询就医记录详情
     * @param businessId
     */
    @GetMapping("/new/updateStatus")
    ResponseVO<DiseaseVO> updateStatus(@RequestParam(value = "businessId",required = false) String businessId, @RequestParam("flowId") String flowId) throws BusinessException;

    /**
     * 根据卡片ID查询发放卡片状态
     */
    @GetMapping("/flow/getFollowupPlanCard")
    @ApiOperation(value = "根据卡片ID查询发放卡片状态", httpMethod = "GET")
    CommonResponse<Integer> getFollowupPlanCard(@RequestParam("follUpCardId") Long follUpCardId);

    /**
     * 根据用药计划id查询卡片列表
     */
    @GetMapping("/flow/getFollowupPlanCardListByMedicationScheduleId")
    @ApiOperation(value = "根据用药计划id查询卡片列表", httpMethod = "GET")
    CommonResponse<List<FollowUpPlanCardDetailVO>> getFollowupPlanCardListByMedicationScheduleId(@RequestParam("medicationScheduleId") Long medicationScheduleId);

    /**
     * 根据日期和医生查询卡片列表
     */
    @GetMapping("/flow/getFollowupPlanCardListByDateAndDoctors")
    @ApiOperation(value = "根据日期和医生查询卡片列表", httpMethod = "GET")
    CommonResponse<List<FollowUpPlanCardDetailVO>> getFollowupPlanCardListByDateAndDoctors(@RequestParam("localDate") LocalDateTime localDate,
                                                                                           @RequestParam("ucDoctorIds") List<Long> ucDoctorIds,
                                                                                           @RequestParam(value = "cardType") Integer cardType);

    /**
     * 根据卡片ID查询发放卡片状态
     */
    @GetMapping("/flow/getFollowupPlanCardDetail")
    @ApiOperation(value = "根据卡片ID查询发放卡片状态", httpMethod = "GET")
    CommonResponse<FollowUpPlanCardDetailVO> getFollowupPlanCardDetail(@RequestParam("follUpCardId") Long follUpCardId);

    /**
     * 根据卡片ID列表查询发放卡片状态
     */
    @PostMapping("/flow/getFollowupPlanCardByIdList")
    @ApiOperation(value = "根据随访计划ID查询随访状态", httpMethod = "POST")
    CommonResponse<List<FollowUpPlanCardDetailVO>> getFollowupPlanCardByIdList(@RequestBody List<Long> follUpCardId);

    /**
     * 根据卡片ID更新卡片状态
     */
    @PostMapping("/flow/updateFollowupPlanCardStatus")
    @ApiOperation(value = "根据卡片ID更新卡片状态", httpMethod = "POST")
    CommonResponse<Void> updateFollowupPlanCardStatus(@RequestBody FollowUpPlanCardUpdateVO followUpPlanCardUpdateVO);

    /**
     * 更新疗效跟踪卡片
     */
    @PostMapping("/flow/updateFollowupPlanCard")
    @ApiOperation(value = "更新疗效跟踪卡片", httpMethod = "POST")
    CommonResponse<Void> updateFollowupPlanCard(@RequestBody FollowUpPlanCardUpdateVO followUpPlanCardUpdateVO);

    /**
     * 保存下一次推送疗效反馈卡片
     *
     * @param followUpPlanCardId 当前推送的疗效反馈的卡片id
     * @param cardSendTime       下次推送时间
     * @return
     */
    @GetMapping("/saveNextFollowUpPlanCard")
    @ApiOperation(value = "保存下一次推送疗效反馈卡片", httpMethod = "GET")
    CommonResponse<Void> saveNextFollowUpPlanCard(@RequestParam("followUpPlanCardId") Long followUpPlanCardId, @RequestParam("cardSendTime") Date cardSendTime);

    @PostMapping("/query/invalidTime")
    @ApiOperation(value = "获取卡片失效时间", httpMethod = "POST")
    CommonResponse<Map<Long,Date>> queryFlowPlanCardInvalidTime(@RequestBody FollowupPlanCardQueryDTO followupPlanCardQueryDTO);
}
