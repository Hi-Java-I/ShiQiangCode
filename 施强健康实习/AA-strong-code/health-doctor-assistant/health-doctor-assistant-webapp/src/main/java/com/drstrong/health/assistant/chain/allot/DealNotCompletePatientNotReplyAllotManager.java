package com.drstrong.health.assistant.chain.allot;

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
import java.util.List;

/**
 * @author liping
 * @version 1.0
 * @title DealNotCompletePatientNotReplyAllotManager
 * @description 已处理未完成（患者未回复）工单分配管理类
 * @create 2023/11/2
 */
@Component
@Slf4j
public class DealNotCompletePatientNotReplyAllotManager extends WorkOrderAllotManager {

    @Resource
    private IWorkOrderService workOrderService;

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Override
    public void handleAllot(AllotDoctorAssistantWorkOrderBO bo) {
        log.info("DealNotCompletePatientNotReplyAllotManager handleAllot start");
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setState(WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode());
        req.setAllocateTag(WorkOrderConstant.ALLOCATE_TAG_DEAL_COMMUNICATE);
        req.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
        req.setLimit(bo.getQueryWorkOrderLimit());
        List<WorkOrderInfoResp> workOrderInfoRespList = workOrderCenterFeignPlus.queryList(req);

        buildWorkOrderBoList(bo, workOrderInfoRespList);

        workOrderService.workOrderPreAllotToPool(bo, bo.getFormalAllotBo());
        workOrderService.workOrderPreAllotToPool(bo, bo.getTestAllotBo());
        workOrderService.dealWorkOrderBufferPool(bo);
    }

}
