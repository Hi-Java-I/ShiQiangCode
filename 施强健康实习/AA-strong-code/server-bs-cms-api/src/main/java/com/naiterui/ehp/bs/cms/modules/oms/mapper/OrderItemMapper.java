package com.naiterui.ehp.bs.cms.modules.oms.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.oms.entity.OrderItem;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderItemVO;
import org.springframework.transaction.annotation.Transactional;

@DS(DsName.EHP)
public interface OrderItemMapper extends BaseMapper<OrderItem> {

    @Transactional(readOnly = true)
    List<OrderItemVO> getByOrderId(@Param("orderId") Long orderId);


    /**
     * 根据处方Id获取处方
     * @param collect
     * @return
     */
    List<OrderItemVO> getRecomIds(@Param("ids")List<Long> collect);
}
