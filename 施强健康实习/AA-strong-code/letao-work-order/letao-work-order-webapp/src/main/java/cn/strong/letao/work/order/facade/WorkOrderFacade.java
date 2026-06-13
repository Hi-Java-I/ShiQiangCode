package cn.strong.letao.work.order.facade;

import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.order.WorkOrderExpireReq;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import static cn.strong.letao.work.order.constants.order.WorkOrderConstant.WORK_ORDER_SOURCES;

/**
 * 工单处理功能服务
 * @author Mars
 * @date 2023/11/1 17:54
 */
@Service
public class WorkOrderFacade {

    @Resource
    private WorkorderInfoService workorderInfoService;

    public Boolean expire(WorkOrderExpireReq workOrderExpireReq) {
        return workorderInfoService.lambdaUpdate()
                .eq(WorkorderInfo::getId, workOrderExpireReq.getId())
                .in(WorkorderInfo::getSource, WORK_ORDER_SOURCES)
                .set(WorkorderInfo::getState, WorkOrderState.EXPIRED.getCode())
                .update(new WorkorderInfo());
    }
}
