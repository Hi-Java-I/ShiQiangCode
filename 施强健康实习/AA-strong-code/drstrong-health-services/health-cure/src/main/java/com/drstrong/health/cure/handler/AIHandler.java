package com.drstrong.health.cure.handler;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.AiSceneCodeWorkOrderTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.feign.pro.AiAssistantFeignPlus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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

    public void doHandleBatchCloseIntelligentFollowup(List<CureReserveOrder> reserveOrders) {
        if (CollectionUtil.isEmpty(reserveOrders)) {
            log.info("处理AI智能处方关闭, 批量关闭场景参数不完整, 批量处理结束 reserveOrders is empty");
            return;
        }
        Set<String> ucDoctorIdPatientIdSet = reserveOrders.stream().filter(reserveOrder -> reserveOrder.getUcDoctorId() != null && reserveOrder.getUcPatientId() != null)
                .map(reserveOrder -> reserveOrder.getUcDoctorId() + StrUtil.UNDERLINE + reserveOrder.getUcPatientId()).collect(Collectors.toSet());

        if (CollectionUtil.isEmpty(ucDoctorIdPatientIdSet)) {
            log.error("AI智能处方关闭 批量处理结束, reserveOrders 中医患信息不完整, reserveOrders = {}", reserveOrders);
            return;
        }

        batchCloseByUcDoctorIdAndPatientIdSet(ucDoctorIdPatientIdSet);
    }

    public void doHandleBatchCloseIntelligentFollowupByReserveVO(List<CureReserveInfoResponse> reserveOrders) {
        if (CollectionUtil.isEmpty(reserveOrders)) {
            log.info("处理AI智能处方关闭, 批量关闭场景参数不完整, 批量处理结束 reserveOrders is empty");
            return;
        }
        Set<String> ucDoctorIdPatientIdSet = reserveOrders.stream().filter(reserveOrder -> reserveOrder.getUcDoctorId() != null && reserveOrder.getUcPatientId() != null)
                .map(reserveOrder -> reserveOrder.getUcDoctorId() + StrUtil.UNDERLINE + reserveOrder.getUcPatientId()).collect(Collectors.toSet());

        if (CollectionUtil.isEmpty(ucDoctorIdPatientIdSet)) {
            log.error("AI智能处方关闭 批量处理结束, reserveOrders 中医患信息不完整, reserveOrders = {}", reserveOrders);
            return;
        }
        batchCloseByUcDoctorIdAndPatientIdSet(ucDoctorIdPatientIdSet);
    }

    private void batchCloseByUcDoctorIdAndPatientIdSet(Set<String> ucDoctorIdPatientIdSet) {

        for (String ucDoctorIdPatientId : ucDoctorIdPatientIdSet) {
            String[] split = ucDoctorIdPatientId.split(StrUtil.UNDERLINE);
            if (split.length != 2) {
                log.error("AI智能处方关闭 获取医患信息失败 ucDoctorIdPatientId={}", ucDoctorIdPatientId);
                continue;
            }
            Long ucDoctorId = Long.valueOf(split[0]);
            Long ucPatientId = Long.valueOf(split[1]);
            List<String> sceneCodeList = Arrays.asList(AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_TRACK_ISSUANCE.getName(), AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_REMINDER_ISSUANCE.getName());
            doHandleCloseIntelligent(ucDoctorId, ucPatientId, sceneCodeList);
        }
    }

    public void doHandleCloseIntelligentFollowup(Long ucDoctorId, Long ucPatientId) {
        List<String> sceneCodeList = Arrays.asList(AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_TRACK_ISSUANCE.getName(), AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_REMINDER_ISSUANCE.getName());
        doHandleCloseIntelligent(ucDoctorId, ucPatientId, sceneCodeList);
    }

    public void doHandleCloseIntelligentUnconfirmedFollowup(Long ucDoctorId, Long ucPatientId) {
        List<String> sceneCodeList = Arrays.asList(AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_DATE_UN_CONFIRM_ISSUANCE.getName());
        doHandleCloseIntelligent(ucDoctorId, ucPatientId, sceneCodeList);
    }
}
