package com.drstrong.health.assistant.service;

import cn.strong.letao.work.order.model.dto.ToBePayDealDto;
import com.drstrong.health.common.vo.im.WorkOrderGroupVO;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 提供 中台工单的相关查询逻辑
 */
public interface ForWorkOrderCenterService {

    List<ToBePayDealDto> getToBePayDealDtos(List<ToBePayDealDto> toBePayDealDtos);

    WorkOrderGroupVO queryWorkOrderGroupIds(Long workOrderId);
}
