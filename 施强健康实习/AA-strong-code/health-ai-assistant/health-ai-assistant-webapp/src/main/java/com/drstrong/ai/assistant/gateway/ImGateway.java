package com.drstrong.ai.assistant.gateway;

import com.drstrong.ai.assistant.core.tools.ReminderSummaryTool;
import com.drstrong.ai.assistant.feign.ImFeign;
import com.drstrong.ai.assistant.model.common.Result;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Im 接口gateway
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:16 2025/7/9
 * @description ：Im 接口gateway
 */
@Component
@Slf4j
public class ImGateway {

    @Resource
    private ImFeign imFeign;

    public Object getRecentGroupChatRecord(Long ucDoctorId, Long ucPatientId) {
        try {
            Result recentGroupChatRecord = imFeign.getRecentGroupChatRecord(ucDoctorId, ucPatientId);
            if (!recentGroupChatRecord.getSuccess()) {
                log.error("获取聊天记录失败，ucDoctorId:{},ucPatientId:{},result:{}", ucDoctorId, ucPatientId, recentGroupChatRecord);
                throw new RuntimeException("获取聊天记录失败");
            }
            log.info("获取聊天记录成功，ucDoctorId:{},ucPatientId:{},result:{}",ucDoctorId, ucPatientId, recentGroupChatRecord);
            return recentGroupChatRecord.getData();
        }catch (Exception e) {
            log.error("获取聊天记录失败，ucDoctorId:{},ucPatientId:{},error:{}", ucDoctorId, ucPatientId, e);
            throw new RuntimeException("获取聊天记录失败");
        }

    }

    public Object pushAiGuideConsultChatSummary(ReminderSummaryTool.ReminderSummaryRequest request) {
        try {
            Result recentAiGuideRecord = imFeign.pushAiGuideConsultChatSummary(request);
            if (!recentAiGuideRecord.getSuccess()) {
                log.error("发送三方小结失败，ucDoctorId:{},ucPatientId:{},result:{}", request.getUcDoctorId(), request.getUcPatientId(), recentAiGuideRecord);
                throw new RuntimeException("发送三方小结失败");
            }
            log.info("发送三方小结成功，ucDoctorId:{},ucPatientId:{},result:{}",request.getUcDoctorId(), request.getUcPatientId(),  recentAiGuideRecord);
            return recentAiGuideRecord.getData();
        }catch (Exception e) {
            log.error("发送三方小结失败，ucDoctorId:{},ucPatientId:{},error:{}", request.getUcDoctorId(), request.getUcPatientId(), e);
            throw new RuntimeException("发送三方小结失败");
        }

    }
}
