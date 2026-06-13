package com.naiterui.ehp.bs.cms.modules.oms.mapper;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.oms.entity.ReturnGoodsOrder;
import com.naiterui.ehp.bs.cms.modules.oms.vo.ReturnGoodsOrderVO;
import org.springframework.transaction.annotation.Transactional;

@DS(DsName.EHP)
public interface ReturnGoodsOrderMapper extends BaseMapper<ReturnGoodsOrder> {

    @Transactional(readOnly = true)
    ReturnGoodsOrderVO getByOrderId(@Param("orderId") Long orderId);

    @Transactional(readOnly = true)
    Page<ReturnGoodsOrderVO> getPage(@Param("page") IPage<ReturnGoodsOrderVO> page,
                                     @Param("ew") QueryWrapper<ReturnGoodsOrderVO> entityWrapper);

}
