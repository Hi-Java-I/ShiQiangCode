package com.drstrong.health.message.fegin;

import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;

import java.util.List;
import java.util.Set;

/**
 * @Auther: yaofeng
 * @Date: 2024/10/14 11:28
 * @Description:
 */
public interface IWorkOrderCenterClient {
    WorkOrderInfoResp getById( Long id);

    List<WorkOrderInfoRespDto> getByIds(List<Long> ids);

    List<WorkOrderInfoResp> queryPostGreList(Long doctorId,Long patientId);

    List<WorkOrderInfoResp> queryPostGreListByType(Long doctorId, Long patientId, Set<Integer> type);

}
