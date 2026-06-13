package com.drstrong.ai.assistant.gateway;

import com.drstrong.ai.assistant.feign.RecommendFeign;
import com.drstrong.ai.assistant.model.common.Result;
import com.drstrong.ai.assistant.model.request.ProactiveServiceRequest;
import com.drstrong.ai.assistant.model.request.AiSceneSaveRequest;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 处方gateway
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 17:35 2025/7/3
 * @description ：处方gateway
 */
@Component
@Slf4j
public class RecommendGateway {

    @Resource
    private RecommendFeign recommendFeign;

    public Object getRecommendInfo(Long ucDoctorId, Long ucPatientId) {
        try {
            Result recentPrescriptionInfo = recommendFeign.getRecentPrescriptionInfo(ucDoctorId, ucPatientId);
            if (!recentPrescriptionInfo.getSuccess()) {
                log.error("获取处方信息失败，ucDoctorId:{},ucPatientId:{},result:{}", ucDoctorId, ucPatientId, recentPrescriptionInfo);
                throw new RuntimeException("获取处方信息失败");
            }
            log.info("获取处方信息成功：ucDoctorId:{},ucPatientId:{},result:{}", ucDoctorId, ucPatientId, recentPrescriptionInfo);
            return recentPrescriptionInfo.getData();
        }catch (Exception e) {
            log.error("获取处方信息失败，ucDoctorId:{},ucPatientId:{},error:{}", ucDoctorId, ucPatientId, e);
            throw new RuntimeException("获取处方信息失败");
        }

    }

    public Object getRecentPrescriptionRequireFlag(Long ucDoctorId, Long ucPatientId) {
        try {
            Result recentPrescriptionInfo = recommendFeign.getRecentPrescriptionRequireFlag(ucDoctorId, ucPatientId);
            if (!recentPrescriptionInfo.getSuccess()) {
                log.error("获取是否来源续方失败，ucDoctorId:{},ucPatientId:{},result:{}", ucDoctorId, ucPatientId, recentPrescriptionInfo);
                throw new RuntimeException("获取是否来源续方失败");
            }
            log.info("获取是否来源续方成功：ucDoctorId:{},ucPatientId:{},result:{}", ucDoctorId, ucPatientId, recentPrescriptionInfo);
            return recentPrescriptionInfo.getData();
        }catch (Exception e) {
            log.error("获取是否来源续方失败，ucDoctorId:{},ucPatientId:{},error:{}", ucDoctorId, ucPatientId, e);
            throw new RuntimeException("获取是否来源续方失败");
        }

    }

    public void aiPostAgentService(ProactiveServiceRequest request) {
        try {
            Result result = recommendFeign.aiPostAgentService(request);
            if (!result.getSuccess()) {
                log.error("调用主动触达场景失败，request:{},result:{}", request, result);
                throw new RuntimeException("获取是否来源续方失败");
            }
            log.info("调用主动触达场景成功，request:{},result:{}", request, result);
        } catch (Exception e) {
            log.error("调用主动触达场景失败，request:{},error:{}", request, e);
            throw new RuntimeException("调用主动触达场景失败");
        }

    }

    public void saveAiAgentAndMsgSendCommonService(AiSceneSaveRequest aiSceneSaveRequest) {
        try {
            log.info("recommend服务调用saveAiAgentAndMsgSendCommonService入参,mqMsg:{}", aiSceneSaveRequest);
            Result<Void> result = recommendFeign.saveAiAgentAndMsgSendCommonService(aiSceneSaveRequest);
            if (!result.getSuccess()) {
                log.error("[recommend服务调用失败:saveAiAgentAndMsgSendCommonService],{}", result);
                throw new RuntimeException("调用saveAiAgentAndMsgSendCommonService失败");
            }
            log.info("recommend服务调用saveAiAgentAndMsgSendCommonService成功");
        } catch (Exception e) {
            log.error("[recommend服务调用异常:saveAiAgentAndMsgSendCommonService]", e);
            throw new RuntimeException("调用saveAiAgentAndMsgSendCommonService异常", e);
        }
    }
}
