package com.drstrong.health.datasync.service.mall.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderDeptDO;

public interface IOrderDeptService extends IService<OmsOrderDeptDO> {

    Long getIncrementValue();

    OmsOrderDeptDO queryByOldOrderDeptId(Long bsOrderDeptId);

    void saveOrUpdateOrderDeptDO(OmsOrderDeptDO omsOrderDeptDO, String lockKey);

    void syncOmsOrderDeptInfo(Long id);
}
