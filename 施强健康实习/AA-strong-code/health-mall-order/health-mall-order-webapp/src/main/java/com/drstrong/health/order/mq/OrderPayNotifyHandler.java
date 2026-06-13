package com.drstrong.health.order.mq;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.MqDelayLevelEnum;
import com.drstrong.health.common.enums.PatientBacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.PatientBacklogOperationEnum;
import com.drstrong.health.common.mq.PrescriptionMqMsg;
import com.drstrong.health.common.mq.RecomStatusJudgeMqMsg;
import com.drstrong.health.common.mq.RecommendTraceMqMsg;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.order.config.MqTopicConfig;
import com.drstrong.health.order.constants.enums.BuyWayEnum;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.dao.mybatis.OmsOrderSkuIncentivePolicyMapper;
import com.drstrong.health.order.handler.PatientBacklogHandler;
import com.drstrong.health.order.model.entity.*;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionDTO;
import com.drstrong.health.order.model.order.SubmitOrderDTO;
import com.drstrong.health.order.model.vo.HealthPrescriptionInfoVO;
import com.drstrong.health.order.remote.outer.plus.IncentiveBusinessRemoteApiPlus;
import com.drstrong.health.order.remote.outer.plus.PrescriptionRemotePlusService;
import com.drstrong.health.order.service.IOrderItemPrescriptionService;
import com.drstrong.health.order.service.IOrderItemService;
import com.drstrong.health.order.service.OrderPrescriptionInstanceService;
import com.drstrong.health.product.model.request.sku.QueryRecommendPolicyResponse;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 支付回调处理工单、处方消息
 *
 * @author zkp
 * @date 2022/8/18 21:55
 */
@Slf4j
@Service
public class OrderPayNotifyHandler extends BaseMqMessageHandler {
    @Resource
    private MqTopicConfig mqTopicConfig;

    @Resource
    private PrescriptionRemotePlusService prescriptionRemotePlusService;

    @Resource
    private OrderPrescriptionInstanceService orderPrescriptionInstanceService;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    public void sendOrderPayNotifyMessage(Map<Integer, Set<Long>> recommendTypeIdsMap, List<OrderDO> childOrderDOList) {
        if (CollectionUtils.isEmpty(recommendTypeIdsMap)) {
            log.warn("OrderPayNotifyHandler sendOrderPayNotifyMessage prescriptionIds is empty!");
            return;
        }
        // 1.先获取中西药处方+协定方
        Set<Long> chineseRecommendIds = recommendTypeIdsMap.getOrDefault(PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode(), Sets.newHashSet());
        Set<Long> westernRecommendIds = recommendTypeIdsMap.getOrDefault(PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode(), Sets.newHashSet());
        Set<Long> agreementRecommendIds = recommendTypeIdsMap.getOrDefault(PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode(), Sets.newHashSet());
        chineseRecommendIds.addAll(westernRecommendIds);
        chineseRecommendIds.addAll(agreementRecommendIds);
        if (CollectionUtil.isNotEmpty(chineseRecommendIds)) {
            Map<Long, MallPrescriptionDTO> prescriptionInfo = prescriptionRemotePlusService.getPrescriptionInfo(chineseRecommendIds);
            chineseRecommendIds.forEach(id -> {
                MallPrescriptionDTO mallPrescriptionDTO = prescriptionInfo.get(id);
                doSendWorkOrderEventTopic(mallPrescriptionDTO.getPrescriptionId(), PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode(), mallPrescriptionDTO.getDoctorId(), mallPrescriptionDTO.getPatientId());
            });
        }
        // 2.在处理健康辅助方的
        Set<Long> healthRecommendIds = recommendTypeIdsMap.getOrDefault(PrescriptionTypeEnum.HEALTH_TYPE.getCode(), Sets.newHashSet());
        if (CollectionUtil.isNotEmpty(healthRecommendIds)) {
            Map<Long, HealthPrescriptionInfoVO> healthPrescriptionInfoVoMap = prescriptionRemotePlusService.getHealthInfo(healthRecommendIds);
            healthRecommendIds.forEach(id -> {
                HealthPrescriptionInfoVO mallPrescriptionDTO = healthPrescriptionInfoVoMap.get(id);
                doSendWorkOrderEventTopic(mallPrescriptionDTO.getPrescriptionId(), PrescriptionTypeEnum.HEALTH_TYPE.getCode(), mallPrescriptionDTO.getDoctorId(), mallPrescriptionDTO.getPatientId());
            });
        }
    }

    private void doSendWorkOrderEventTopic(Long recomId, Integer bussinessType, Long doctorId, Long patientId) {
        RecomStatusJudgeMqMsg recomStatusJudgeMqMsg = new RecomStatusJudgeMqMsg();
        recomStatusJudgeMqMsg.setRecomId(recomId);
        recomStatusJudgeMqMsg.setPrescriptionStatus(PrescriptionConstant.EVENT_COMMON);
        recomStatusJudgeMqMsg.setDoctorId(doctorId);
        recomStatusJudgeMqMsg.setPatientId(patientId);
        recomStatusJudgeMqMsg.setReason(WorkOrderConstant.AutoCompleteReason.TO_PURCHASE_PATIENT_BUY);

        RecomStatusJudgeMqMsg recomStatusJudgeNewMqMsg = new RecomStatusJudgeMqMsg();
        recomStatusJudgeNewMqMsg.setRecomId(recomId);
        recomStatusJudgeNewMqMsg.setPrescriptionStatus(PrescriptionConstant.EVENT_COMMON);
        recomStatusJudgeNewMqMsg.setDoctorId(doctorId);
        recomStatusJudgeNewMqMsg.setPatientId(patientId);
        recomStatusJudgeNewMqMsg.setReason(WorkOrderConstant.AutoCompleteReason.TO_PURCHASE_PATIENT_BUY);

        this.sendMsg(mqTopicConfig.getWorkOrderEventTopic(), mqTopicConfig.getPrescriptionBuyTag(), recomStatusJudgeMqMsg);
        this.sendMsg(mqTopicConfig.getWorkOrderEventTopic(), mqTopicConfig.getOrderStatusChangeTag(), recomStatusJudgeNewMqMsg);
        //购买处方存在活动，保存活动记录
        PrescriptionMqMsg prescriptionMqMsg = PrescriptionMqMsg.builder().recomId(recomId).recomType(bussinessType).build();
        this.sendMsg(mqTopicConfig.getPrescriptionPaySuccessTopic(), null, prescriptionMqMsg);
        log.info("患者支付成功,处方id:{}", prescriptionMqMsg);
    }


    public void handlePrescriptionUnpaidBacklog(String parentOrderSn) {
        log.info("患者完成待支付待办, parentOrderSn:{}", parentOrderSn);
        if (StrUtil.isEmpty(parentOrderSn)) {
            return;
        }
        // 查询对应的关联处方父SN
        List<OrderPrescriptionInstanceDO> orderPrescriptionInstanceDOList = orderPrescriptionInstanceService.list(Wrappers.<OrderPrescriptionInstanceDO>lambdaQuery()
                .eq(OrderPrescriptionInstanceDO::getOrderParentSn, parentOrderSn)
                .eq(OrderPrescriptionInstanceDO::getDelFlag, DelFlagEnum.NO.getValue()));
        if (CollectionUtil.isEmpty(orderPrescriptionInstanceDOList)) {
            log.error("该订单查询不到关联处方, parentOrderSn:{}", parentOrderSn);
            return;
        }
        for (OrderPrescriptionInstanceDO orderPrescriptionInstanceDO : orderPrescriptionInstanceDOList) {
            String parentInstanceSn = orderPrescriptionInstanceDO.getInstanceSn();
            patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.PRESCRIPTION_UNPAID.getValue(),
                    PatientBacklogOperationEnum.COMPLETE_PRESCRIPTION_UNPAID.getValue(), parentInstanceSn);
        }
    }
}
