package com.drstrong.health.assistant.strategy.FeedbackResult;

import com.drstrong.health.assistant.bo.EfficacyFeedbackBO;
import com.drstrong.health.assistant.feign.pro.FollowUpCardFeignPlus;
import com.drstrong.health.assistant.feign.pro.RecomFeignPlus;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.util.DateUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.FlowFeedbackResultEnum;
import com.drstrong.health.common.enums.PrescriptionEffectivenessSourceEnum;
import com.drstrong.health.common.followup.FollowUpPlanCardDetailVO;
import com.drstrong.health.common.mq.workOrder.business.FollowingFeedbackCreateMqMsg;
import com.drstrong.health.common.request.prescription.DetermineEffectivenessReq;
import com.drstrong.health.order.model.old.MedicationRecom;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 疗效反馈卡片填写结果处理策略
 *
 * @Author: zsy
 * @Date: 2024/11/21 16:42
 */
@Service
@Slf4j
public class FeedbackResultContext {
    @Resource
    private RecomFeignPlus recomFeignPlus;
    @Resource
    private FollowUpCardFeignPlus followUpCardFeignPlus;
    @Resource
    private MqMessageHandler mqMessageHandler;

    @Value("${rocketmq.doctor.assistant.topic}")
    private String topIdDoctorAssistantWorkOrder;
    @Value("${rocketmq.doctor.assistant.followingFeedbackCreate.tag}")
    private String gIdWorkOrderFollowingFeedbackCreateEvent;

    private static Pattern p = Pattern.compile("\\d+");

    // 定义一个Map来存放策略
    private static final Map<FlowFeedbackResultEnum, FeedbackResultHandler> HANDLER_MAP = new ConcurrentHashMap<>();

    {
        HANDLER_MAP.put(FlowFeedbackResultEnum.FLOW_RESULT_DURING_MEDICATION, new DuringMedicationHandler());
        HANDLER_MAP.put(FlowFeedbackResultEnum.FLOW_RESULT_LOSS_TO_FOLLOW_UP, new EffectivenessHandler());
        HANDLER_MAP.put(FlowFeedbackResultEnum.FLOW_RESULT_CURE, new EffectivenessHandler());
        HANDLER_MAP.put(FlowFeedbackResultEnum.FLOW_RESULT_EFFECTIVE, new EffectivenessHandler());
        HANDLER_MAP.put(FlowFeedbackResultEnum.FLOW_RESULT_INVALID, new InvalidResultHandler());
    }

    // 根据FeedbackResultEnum选择策略进行处理
    public void handleFeedback(EfficacyFeedbackBO bo, FollowUpPlanCardDetailVO followupPlanCardDetail) {
        FlowFeedbackResultEnum flowFeedbackResultEnum = FlowFeedbackResultEnum.getByCode(bo.getFlowFeedbackResultStatus());
        FeedbackResultHandler handler = HANDLER_MAP.get(flowFeedbackResultEnum);

        if (handler != null) {
            handler.handle(bo, followupPlanCardDetail);
        }
    }

    // 策略接口
    public interface FeedbackResultHandler {
        void handle(EfficacyFeedbackBO bo, FollowUpPlanCardDetailVO followupPlanCardDetail);
    }

    // 判断疗效反馈结果,用药中，生成下一次疗效反馈卡片
    public class DuringMedicationHandler implements FeedbackResultHandler {
        @Override
        public void handle(EfficacyFeedbackBO bo, FollowUpPlanCardDetailVO followupPlanCardDetail) {
            Date date = DateUtil.getLocalDateDayStartConvertToDate(bo.getMedicationEndDate());
            followUpCardFeignPlus.saveNextFollowUpPlanCard(bo.getFollowUpPlanCardId(), date);
        }
    }

    // 选择 失访/有效/治愈 保存疗效判定结果
    public class EffectivenessHandler implements FeedbackResultHandler {
        @Override
        public void handle(EfficacyFeedbackBO bo, FollowUpPlanCardDetailVO followupPlanCardDetail) {
            MedicationRecom medicationRecom = recomFeignPlus.getBySerialNumbers(Collections.singleton(followupPlanCardDetail.getSerialNumber())).get(0);
            DetermineEffectivenessReq determineEffectivenessReq = buildDetermineEffectivenessReq(bo, followupPlanCardDetail, medicationRecom);
            recomFeignPlus.determineOrUpdateEffectiveness(determineEffectivenessReq);
        }
    }

    // 选择无效时
    public class InvalidResultHandler implements FeedbackResultHandler {
        @Override
        public void handle(EfficacyFeedbackBO bo, FollowUpPlanCardDetailVO followupPlanCardDetail) {
            MedicationRecom medicationRecom = recomFeignPlus.getBySerialNumbers(Collections.singleton(followupPlanCardDetail.getSerialNumber())).get(0);
            // 健管填写直接入库
            if (AccountTypeEnum.DOCTOR_ASSISTANT.getValue().equals(bo.getCommitAccountType())) {
                DetermineEffectivenessReq determineEffectivenessReq1 = buildDetermineEffectivenessReq(bo, followupPlanCardDetail, medicationRecom);
                recomFeignPlus.determineOrUpdateEffectiveness(determineEffectivenessReq1);
            } else {
                // 患者填写，生成工单
                FollowingFeedbackCreateMqMsg mqMsg = buildFollowingFeedbackCreateMqMsg(followupPlanCardDetail, medicationRecom.getId());
                mqMessageHandler.sendMsg(topIdDoctorAssistantWorkOrder, gIdWorkOrderFollowingFeedbackCreateEvent, mqMsg);
            }
        }
    }

    private DetermineEffectivenessReq buildDetermineEffectivenessReq(EfficacyFeedbackBO bo, FollowUpPlanCardDetailVO followupPlanCardDetail, MedicationRecom medicationRecom) {
        DetermineEffectivenessReq req = new DetermineEffectivenessReq();
        req.setOperationType(0);
        req.setSerialNumber(followupPlanCardDetail.getSerialNumber());
        req.setDetermineResult(bo.getFlowFeedbackResultStatus());
        if (AccountTypeEnum.DOCTOR_ASSISTANT.getValue().equals(bo.getCommitAccountType())) {
            req.setOriginalSource(PrescriptionEffectivenessSourceEnum.DA_WORK_ORDER.getValue());
        } else {
            req.setOriginalSource(PrescriptionEffectivenessSourceEnum.PATIENT.getValue());
        }
        req.setRecomId(medicationRecom.getId());
        req.setUcUserId(bo.getCommitUserId());
        req.setRoleType(bo.getCommitAccountType());
        return req;
    }

    private FollowingFeedbackCreateMqMsg buildFollowingFeedbackCreateMqMsg(FollowUpPlanCardDetailVO detailVO, Long PrescriptionId) {
        FollowingFeedbackCreateMqMsg mqMsg = new FollowingFeedbackCreateMqMsg();
        mqMsg.setUcDoctorId(detailVO.getUcDoctorId());
        mqMsg.setUcPatientId(detailVO.getUcPatientId());
        mqMsg.setRecommendSerialNumber(detailVO.getSerialNumber());
        mqMsg.setPatientMedicationScheduleId(String.valueOf(detailVO.getMedicationScheduleId()));
        mqMsg.setPrescriptionId(PrescriptionId);
        String str = detailVO.getCardName();
        Matcher matcher = p.matcher(str);
        String num = null;
        while (matcher.find()) {
            num = matcher.group();
        }
        mqMsg.setFeedbackNumber(Objects.isNull(num) ? null : Integer.valueOf(num));
        mqMsg.setBadFollowUpPlanCardId(detailVO.getId());
        return mqMsg;
    }

}

