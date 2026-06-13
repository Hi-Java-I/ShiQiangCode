//package com.naiterui.ehp.bs.emr.remote;
//
//
//import com.drstrong.health.common.constant.ServiceNameConstants;
//import com.drstrong.health.common.model.CommonResponse;
//import com.drstrong.health.followup.remote.domain.dto.MedicationCycleGenerateDTO;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestParam;
//
//@FeignClient(name = ServiceNameConstants.FOLLOWUP)
//public interface IFollowFeignClient {
//
//
//    /**
//     * 创建线下处方随访计划
//     * @param dto
//     * @return
//     */
//    @PostMapping("/inner/followup/offlinePres/create")
//    CommonResponse<String> offlinePresCreate(@RequestBody MedicationCycleGenerateDTO dto);
//
//
//    /**
//     * 创建线下处方随访计划
//     * @param serialNumber
//     * @return
//     */
//    @PostMapping("/inner/followup/cancel")
//    CommonResponse<String> cancel(@RequestParam("serialNumber") String serialNumber);
//}
