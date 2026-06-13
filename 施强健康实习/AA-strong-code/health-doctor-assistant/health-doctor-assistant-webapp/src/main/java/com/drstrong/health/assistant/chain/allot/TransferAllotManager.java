package com.drstrong.health.assistant.chain.allot;

import cn.hutool.core.collection.CollUtil;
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
 * @title TransferAllotManager
 * @description 转交工单分配管理类
 * @create 2023/12/11
 */
@Component
@Slf4j
public class TransferAllotManager extends WorkOrderAllotManager {

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource
    private IWorkOrderService workOrderService;

    @Override
    public void handleAllot(AllotDoctorAssistantWorkOrderBO bo) {
        log.info("TransferAllotManager handleAllot start");
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setState(WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode());
        req.setTransferFlag(WorkOrderConstant.TRANSFER);
        req.setLimit(bo.getQueryWorkOrderLimit());
        List<WorkOrderInfoResp> transferWorkOrderList = workOrderCenterFeignPlus.queryList(req);

        if (CollUtil.isEmpty(transferWorkOrderList)) {
            nextManager.handleAllot(bo);
            return;
        }

        buildWorkOrderBoList(bo, transferWorkOrderList);

        workOrderService.workOrderPreAllotToPool(bo, bo.getFormalAllotBo());
        workOrderService.workOrderPreAllotToPool(bo, bo.getTestAllotBo());
        bo.buildAllotEndFlag();

        if (Objects.equals(Boolean.TRUE, bo.getAllotEndFlag())) {
            log.info("TransferAllotManager handleAllot end -> save result");
            workOrderService.dealWorkOrderBufferPool(bo);
        } else {
            nextManager.handleAllot(bo);
        }
    }

}
