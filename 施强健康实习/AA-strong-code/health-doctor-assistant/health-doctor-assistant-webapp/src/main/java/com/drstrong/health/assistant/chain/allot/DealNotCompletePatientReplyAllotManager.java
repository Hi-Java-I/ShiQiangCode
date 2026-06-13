package com.drstrong.health.assistant.chain.allot;

import cn.hutool.core.collection.CollUtil;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.drstrong.health.assistant.bo.AllotDoctorAssistantWorkOrderBO;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.service.IDaPatientReplyWorkOrderRelationService;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.WorkOrderStateTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liping
 * @version 1.0
 * @title DealNotCompletePatientNotReplyAllotManager
 * @description 已处理未完成（患者回复）工单分配管理类
 * @create 2023/11/2
 */
@Component
@Slf4j
public class DealNotCompletePatientReplyAllotManager extends WorkOrderAllotManager {

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource
    private IDaPatientReplyWorkOrderRelationService daPatientReplyWorkOrderRelationService;

    @Resource
    private IWorkOrderService workOrderService;

    @Override
    public void handleAllot(AllotDoctorAssistantWorkOrderBO bo) {
        log.info("DealNotCompletePatientReplyAllotManager handleAllot start");

        // 查询患者回复工单关联表
        Set<Long> patientReplyWorkOrderIdSet = daPatientReplyWorkOrderRelationService.queryNotDelReplySet();

        // 不存在已完成待处理（患者回复）关系则直接进入下个责任链->未处理未完成/未处理工单分配
        if (CollUtil.isEmpty(patientReplyWorkOrderIdSet)) {
            nextManager.handleAllot(bo);
            return;
        }

        List<WorkOrderInfoResp> patientReplyWorkOrderList = getPatientReplyWorkOrderList(patientReplyWorkOrderIdSet, bo);

        if (CollUtil.isEmpty(patientReplyWorkOrderList)) {
            nextManager.handleAllot(bo);
            return;
        }

        buildWorkOrderBoList(bo, patientReplyWorkOrderList);

        workOrderService.workOrderPreAllotToPool(bo, bo.getFormalAllotBo());
        workOrderService.workOrderPreAllotToPool(bo, bo.getTestAllotBo());
        bo.buildAllotEndFlag();

        if (Objects.equals(Boolean.TRUE, bo.getAllotEndFlag())) {
            log.info("DealNotCompletePatientReplyAllotManager handleAllot end -> save result");
            workOrderService.dealWorkOrderBufferPool(bo);
        } else {
            nextManager.handleAllot(bo);
        }
    }

    /**
     * @title 获取已处理未完成（患者回复）工单列表
     * @description
     * @author liping
     * @create 2023/12/6
     * @version 1.0
     * @param[1] patientReplyEntityList
     * @return List<WorkOrderInfoResp>
     */
    private List<WorkOrderInfoResp> getPatientReplyWorkOrderList(Set<Long> patientReplyWorkOrderIdList, AllotDoctorAssistantWorkOrderBO bo) {
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setState(WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode());
        req.setAllocateTag(WorkOrderConstant.ALLOCATE_TAG_DEAL_COMMUNICATE);
        req.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
        req.setIds(patientReplyWorkOrderIdList);
        req.setLimit(bo.getQueryWorkOrderLimit());
        List<WorkOrderInfoResp> tempList = workOrderCenterFeignPlus.queryList(req);
        List<WorkOrderInfoResp> patientReplyWorkOrderList = new ArrayList<>(tempList);
        patientReplyWorkOrderList = patientReplyWorkOrderList.stream().distinct().collect(Collectors.toList());
        return patientReplyWorkOrderList;
    }

}
