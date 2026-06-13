package com.drstrong.health.assistant.chain.allot;

import cn.hutool.core.collection.CollUtil;
import cn.strong.common.base.SortedPageRequest;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.drstrong.health.assistant.bo.AllotDoctorAssistantWorkOrderBO;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.WorkOrderStateTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author liping
 * @version 1.0
 * @title NotDealAndNotCompleteAllotManager
 * @description 未处理未完成/未处理工单分配管理类
 * @create 2023/11/30
 */
@Component
@Slf4j
public class NotDealAndNotCompleteAllotManager extends WorkOrderAllotManager {

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource
    private IWorkOrderService workOrderService;

    @Override
    public void handleAllot(AllotDoctorAssistantWorkOrderBO bo) {
        log.info("NotDealAndNotCompleteAllotManager handleAllot start");
        Set<Integer> allocateSet = new HashSet<>();
        allocateSet.add(WorkOrderConstant.ALLOCATE_TAG_NOT_DEAL);
        allocateSet.add(WorkOrderConstant.ALLOCATE_TAG_DEAL_NOT_COMMUNICATE);

        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setAllocateTags(allocateSet);
        req.setState(WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode());
        req.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
        LinkedHashMap<String, SortedPageRequest.Direction> sortMap = new LinkedHashMap<>();
        sortMap.put("id", SortedPageRequest.Direction.ASC);
        req.setSortMap(sortMap);
        req.setLimit(bo.getQueryWorkOrderLimit());
        List<WorkOrderInfoResp> workOrderInfoRespList = workOrderCenterFeignPlus.queryList(req);

        if (CollUtil.isEmpty(workOrderInfoRespList)) {
            nextManager.handleAllot(bo);
            return;
        }

        buildWorkOrderBoList(bo, workOrderInfoRespList);

        workOrderService.workOrderPreAllotToPool(bo, bo.getFormalAllotBo());
        workOrderService.workOrderPreAllotToPool(bo, bo.getTestAllotBo());
        bo.buildAllotEndFlag();

        if (Objects.equals(Boolean.TRUE, bo.getAllotEndFlag())) {
            log.info("NotDealAndNotCompleteAllotManager handleAllot end -> save result");
            workOrderService.dealWorkOrderBufferPool(bo);
        } else {
            nextManager.handleAllot(bo);
        }
    }

}
