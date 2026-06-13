package com.naiterui.ehp.bs.patient.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.followup.FollowUpPlanCardDetailVO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author huangpeng
 * @description IFollowFeignClient
 * @since 2025/8/12
 */
@FeignClient(name = ServiceNameConstants.FOLLOWUP)
public interface IFollowFeignClient {


    /**
     * 根据卡片ID列表查询发放卡片状态
     */
    @PostMapping("/inner/followup/flow/getFollowupPlanCardByIdList")
    @ApiOperation(value = "根据卡片ID列表查询发放卡片状态", httpMethod = "POST")
    CommonResponse<List<FollowUpPlanCardDetailVO>> getFollowupPlanCardByIdList(@RequestBody List<Long> follUpCardId);


    @PostMapping("/inner/followup/pageQuery/followUpPlanCard")
    CommonResponse<PageResult<FollowUpPlanCardDetailVO>> pageQueryFollowUpPlanCard(@RequestParam("doctorUcId") Long doctorUcId, @RequestParam(value = "pageNo") Integer pageNo, @RequestParam(value = "pageSize") Integer pageSize, @RequestParam(value = "patientUcId") Long patientUcId);


    @PostMapping("/inner/followup/pageQuery/followUpPlanCard/patientProfileSearchKey")
    CommonResponse<PageResult<FollowUpPlanCardDetailVO>> pageQueryFollowUpPlanCardAndPatientProfileSearchKey(@RequestParam("doctorUcId") Long doctorUcId,
                                                                                                                    @RequestParam(value = "pageNo") Integer pageNo,
                                                                                                                    @RequestParam(value = "pageSize") Integer pageSize,
                                                                                                                    @RequestParam(value = "patientProfileSearchKey", required = false) String patientProfileSearchKey,
                                                                                                                    @RequestParam(value = "patientUcId") Long patientUcId);

    /**
     * 根据用药计划id查询卡片列表
     */
    @GetMapping("/inner/followup/flow/getFollowupPlanCardListByMedicationScheduleId")
    @ApiOperation(value = "根据用药计划id查询卡片列表", httpMethod = "GET")
    CommonResponse<List<FollowUpPlanCardDetailVO>> getFollowupPlanCardListByMedicationScheduleId(@RequestParam("medicationScheduleId") Long medicationScheduleId);
}
