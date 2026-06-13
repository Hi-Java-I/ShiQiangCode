package com.drstrong.ai.assistant.feign;

import com.drstrong.ai.assistant.core.tools.ReminderSummaryTool;
import com.drstrong.ai.assistant.model.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * im feign
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:37 2025/7/9
 * @description ：im feign
 */
@FeignClient(name = "health-im", url = "${health-im.url:}")
public interface ImFeign {

    @GetMapping(value = "/im/messages/recentGroupChatRecord")
    Result getRecentGroupChatRecord(@RequestParam(value = "doctorUcId") Long doctorUcId,
                                    @RequestParam(value = "patientUcId") Long patientUcId);

    @PostMapping(value = "/im/chat-summary/pushAiGuideConsultChatSummary")
    Result pushAiGuideConsultChatSummary(@RequestBody ReminderSummaryTool.ReminderSummaryRequest request);

}
