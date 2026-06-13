package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.strong.letao.work.order.constants.OperateActionEnum;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderProcessingLogRespDto;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.DaEvaluationWorkOrderMapper;
import com.drstrong.health.assistant.entity.DaEvaluationWorkOrder;
import com.drstrong.health.assistant.entity.DaSatisfactionEvaluation;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.model.request.DaEvaluationWorkOrderReq;
import com.drstrong.health.assistant.model.response.DaEvaluationWorkOrderVo;
import com.drstrong.health.assistant.model.response.SatisfactionEvaluationResp;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.service.DaEvaluationWorkOrderService;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 满意度评价 工单关联表 服务实现类
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-11-07
 */
@Service
@Slf4j
public class DaEvaluationWorkOrderServiceImpl extends ServiceImpl<DaEvaluationWorkOrderMapper, DaEvaluationWorkOrder> implements DaEvaluationWorkOrderService {

    @Resource
    private WorkOrderEventParent workOrderEventParent;

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    // 待优化项 1.日志改为查询一次 2.中台提供分组查询工单日志接口
    // map<workOrderId, List<WorkOrderProcessingLogRespDto>>
    // map<erpId, DaDoctorAssistantVO>
    @Override
    public void saveDaEvaluationWorkOrderByWorkOrderInfoRespDtoListAndDaSatisfactionEvaluation(List<WorkOrderInfoRespDto> workOrderInfoRespDtos, DaSatisfactionEvaluation evaluation) {
        List<DaEvaluationWorkOrder> evaluationWorkOrders = new ArrayList<>();
        if (CollUtil.isEmpty(workOrderInfoRespDtos)) {
            log.info("saveDaEvaluationWorkOrderByWorkOrderInfoRespDtoListAndDaSatisfactionEvaluation workOrderInfoRespDtos列表为空");
            return;
        }
        for (WorkOrderInfoRespDto workOrder: workOrderInfoRespDtos){
            List<WorkOrderProcessingLogRespDto> processLogList = workOrderCenterFeignPlus.queryWorkOrderProcessById(workOrder.getId());
            Set<String> erpIdSet = processLogList.stream().filter(item -> (Objects.equals(item.getOperateAction(), OperateActionEnum.DEAL.getCode()) || Objects.equals(item.getOperateAction(), OperateActionEnum.ASSISTANT_COMPLETE.getCode()))).map(WorkOrderProcessingLogRespDto::getOperateErpSn).collect(Collectors.toSet());
            if (CollUtil.isEmpty(erpIdSet)){
                log.error("找不到erpSn workOrder:{}", JSONObject.toJSONString(workOrder));
                continue;
            }
            List<DaDoctorAssistantVO> daDoctorAssistantVOList = workOrderEventParent.selectByErpIdList(new ArrayList<>(erpIdSet));
            if (CollUtil.isEmpty(daDoctorAssistantVOList)){
                log.error("找不到erpSn workOrder:{}", JSONObject.toJSONString(workOrder));
                continue;
            }
            for (DaDoctorAssistantVO daDoctorAssistantVo : daDoctorAssistantVOList) {
                DaEvaluationWorkOrder daEvaluationWorkOrder = getDaEvaluationWorkOrder(evaluation, workOrder, daDoctorAssistantVo);
                evaluationWorkOrders.add(daEvaluationWorkOrder);
            }
        }
        this.saveBatch(evaluationWorkOrders);
        log.info("生成关联关系 evaluationWorkOrders:{}",JSONObject.toJSONString(evaluationWorkOrders));
    }

    private static DaEvaluationWorkOrder getDaEvaluationWorkOrder(DaSatisfactionEvaluation evaluation, WorkOrderInfoRespDto workOrder, DaDoctorAssistantVO daDoctorAssistantVo) {
        DaEvaluationWorkOrder daEvaluationWorkOrder = new DaEvaluationWorkOrder();
        daEvaluationWorkOrder.setUcDoctorAssistantId(daDoctorAssistantVo.getUcUserId());
        daEvaluationWorkOrder.setAssistantName(daDoctorAssistantVo.getRealName());
        daEvaluationWorkOrder.setErpId(daDoctorAssistantVo.getErpId());
        daEvaluationWorkOrder.setEvaluationId(evaluation.getId());
        daEvaluationWorkOrder.setWorkOrderId(workOrder.getId());
        daEvaluationWorkOrder.setBusinessType(workOrder.getBusinessType());
        return daEvaluationWorkOrder;
    }

    @Override
    public List<DaEvaluationWorkOrder> selectByWorkOrderIds(Collection<Long> collection) {
        if (CollectionUtils.isEmpty(collection)){
            return new ArrayList<>();
        }
        return this.baseMapper.selectByWorkOrderIds(collection);
    }

    @Override
    public List<SatisfactionEvaluationResp> listByWorkOrderIds(List<Long> workOrderIds) {
        if (CollectionUtils.isEmpty(workOrderIds)){
            return new ArrayList<>();
        }
        return this.baseMapper.listByWorkOrderIds(workOrderIds);
    }

    @Override
    public List<SatisfactionEvaluationResp> list(DaEvaluationWorkOrderReq daEvaluationWorkOrderReq) {
        if (Objects.isNull(daEvaluationWorkOrderReq)) {
            return new ArrayList<>();
        }
        if (Objects.nonNull(daEvaluationWorkOrderReq.getEvaluateTimeEnd())) {
            daEvaluationWorkOrderReq.setEvaluateTimeEnd(daEvaluationWorkOrderReq.getEvaluateTimeEnd().plusDays(1));
        }
        return this.baseMapper.list(daEvaluationWorkOrderReq);
    }

    @Override
    public int getUnsatisfiedCount(LocalDateTime startTime, LocalDateTime endTime) {
        Integer count = this.baseMapper.getUnsatisfiedCount(startTime, endTime);
        return count != null ? count : 0;
    }

    @Override
    public int getSatisfiedCount(LocalDateTime startTime, LocalDateTime endTime) {
        Integer count = this.baseMapper.getSatisfiedCount(startTime, endTime);
        return count != null ? count : 0;
    }

    @Override
    public List<SatisfactionEvaluationResp> listByCreatedAt(
            LocalDateTime startTime,
            LocalDateTime endTime,
            List<Integer> evaluateResults
    ) {
        if (CollectionUtils.isEmpty(evaluateResults)) {
            return new ArrayList<>();
        }
        return this.baseMapper.listByCreatedAt(startTime, endTime, evaluateResults);
    }

}
