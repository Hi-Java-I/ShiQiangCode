package com.drstrong.health.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.order.model.entity.OmsOrderIncomeSnapshotDO;

import java.util.List;

/**
 * <p>
 * 订单收入快照 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2024-01-06
 */
public interface IOmsOrderIncomeSnapshotService extends IService<OmsOrderIncomeSnapshotDO> {

    List<OmsOrderIncomeSnapshotDO> getOmsOrderIncomeByOrderSns(List<String> orderSns);

}
