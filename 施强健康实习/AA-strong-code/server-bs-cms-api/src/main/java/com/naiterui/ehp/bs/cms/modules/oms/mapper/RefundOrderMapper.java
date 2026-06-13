package com.naiterui.ehp.bs.cms.modules.oms.mapper;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.oms.entity.RefundOrder;
import org.springframework.transaction.annotation.Transactional;

@DS(DsName.EHP)
public interface RefundOrderMapper extends BaseMapper<RefundOrder> {

    @Transactional(readOnly = true)
    RefundOrder findByOrderId(@Param("orderId") Long orderId);
}
