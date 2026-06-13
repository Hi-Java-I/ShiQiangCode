package com.naiterui.ehp.bs.emr.handler;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.enums.AiSceneCodeWorkOrderTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import com.naiterui.ehp.bs.emr.remote.plus.AiAssistantFeignPlus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Service
@Slf4j
public class AIHandler {

    @Resource
    private AiAssistantFeignPlus aiAssistantFeignPlus;

    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void doHandleCloseIntelligent(Long ucDoctorId, Long ucPatientId, List<String> sceneCodeList) {
        log.info("处理AI智能处方关闭,ucDoctorId:{},ucPatientId:{}, sceneCodeList={}", ucDoctorId, ucPatientId, sceneCodeList);
        if (ucDoctorId == null || ucPatientId == null || ucDoctorId <= 0 || ucPatientId <= 0) {
            log.info("AI智能处方关闭 医患信息不完整, 无法处理关闭智能体, 直接结束");
            return;
        }
        if (CollectionUtil.isEmpty(sceneCodeList)) {
            log.info("AI智能处方关闭 关闭场景参数不完整, 无法处理关闭智能体, 直接结束");
            return;
        }

        AiSceneRequest aiSceneRequest = AiSceneRequest.builder().doctorUserId(ucDoctorId).patientUserId(ucPatientId)
                .sceneCodes(sceneCodeList).openState(YesNoEnum.YES.getValue()).build();
        Boolean sceneClose = aiAssistantFeignPlus.aiSceneClose(aiSceneRequest);
        log.info("处理AI智能处方关闭, 结果: {}, ucDoctorId:{},ucPatientId:{}, sceneCodeList={}", sceneClose, ucDoctorId, ucPatientId, sceneCodeList);
    }

    public void doHandleCloseIntelligentFollowup(Long ucDoctorId, Long ucPatientId) {
        List<String> sceneCodeList = Arrays.asList(AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_TRACK_ISSUANCE.getName(), AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_REMINDER_ISSUANCE.getName());
        doHandleCloseIntelligent(ucDoctorId, ucPatientId, sceneCodeList);
    }

    public void doHandleCloseIntelligentUnconfirmedFollowup(Long ucDoctorId, Long ucPatientId) {
        List<String> sceneCodeList = Arrays.asList(AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_DATE_UN_CONFIRM_ISSUANCE.getName());
        doHandleCloseIntelligent(ucDoctorId, ucPatientId, sceneCodeList);
    }

    public void doHandleCloseIntelligentSupplementMedicalRecord(Long ucDoctorId, Long ucPatientId) {
        List<String> sceneCodeList = Arrays.asList(AiSceneCodeWorkOrderTypeEnum.SUPPLEMENT_MEDICAL_RECORD_ISSUANCE.getName());
        doHandleCloseIntelligent(ucDoctorId, ucPatientId, sceneCodeList);
    }
}
