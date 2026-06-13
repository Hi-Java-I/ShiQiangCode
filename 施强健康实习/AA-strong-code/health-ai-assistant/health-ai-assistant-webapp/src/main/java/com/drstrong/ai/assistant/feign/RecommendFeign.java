package com.drstrong.ai.assistant.feign;

import com.drstrong.ai.assistant.model.common.Result;
import com.drstrong.ai.assistant.model.request.ProactiveServiceRequest;
import com.drstrong.ai.assistant.model.request.AiSceneSaveRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 处方feign
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:35 2025/7/9
 * @description ：处方feign
 */
@FeignClient(name = "health-recommend", url = "${health-recommend.url:}")
public interface RecommendFeign {

    @GetMapping(value = "/prescription/main/recentPrescriptionInfo")
    Result getRecentPrescriptionInfo(@RequestParam(value = "doctorUcId") Long doctorUcId,
                                     @RequestParam(value = "patientUcId") Long patientUcId);


    @GetMapping(value = "/prescription/main/recentPrescriptionRequireFlag")
    Result getRecentPrescriptionRequireFlag(@RequestParam(value = "doctorUcId") Long doctorUcId, @RequestParam(value = "patientUcId") Long patientUcId);


    @PostMapping(value = "/inner/recommend/ai/saveAiAgentAndMsgSendCommonService")
    Result<Void> saveAiAgentAndMsgSendCommonService(@RequestBody AiSceneSaveRequest aiSceneSaveRequest);


    @PostMapping(value = "/prescription/ai/agent/aiPostAgentService")
    Result aiPostAgentService(@RequestBody ProactiveServiceRequest request);

}
