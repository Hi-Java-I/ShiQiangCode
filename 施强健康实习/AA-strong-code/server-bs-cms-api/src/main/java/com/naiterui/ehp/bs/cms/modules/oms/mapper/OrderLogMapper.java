package com.naiterui.ehp.bs.cms.modules.oms.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.oms.entity.OrderLog;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderLogVO;
import org.springframework.transaction.annotation.Transactional;

@DS(DsName.EHP)
public interface OrderLogMapper extends BaseMapper<OrderLog> {

    @Transactional(readOnly = true)
    List<OrderLogVO> getByOrderId(@Param("orderId") Long orderId);
}
