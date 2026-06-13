package com.naiterui.ehp.bs.cms.modules.wms.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.wms.vo.OrderProductVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.ReturnOrderProductVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@DS(DsName.EHP)
public interface OrderProductMapper extends BaseMapper<OrderProductVO> {
    /**
     * 获取商品数据（分页）
     * @param entityWrapper
     * @return
     */
    @Transactional(readOnly = true)
    Page<OrderProductVO> selectProductPage(@Param("page") IPage<OrderProductVO> page, @Param("ew") Wrapper<OrderProductVO> entityWrapper);

    /**
     * 获取商品退款数据（分页）
     * @param entityWrapper
     * @return
     */
    @Transactional(readOnly = true)
    Page<ReturnOrderProductVO> selectReturnProductPage(@Param("page") IPage<ReturnOrderProductVO> page, @Param("ew") Wrapper<OrderProductVO> entityWrapper);

    /**
     * 获取商品数据
     * @param orderVOQueryWrapper
     * @return
     */
    @Transactional(readOnly = true)
    List<OrderProductVO> selectAllProduct(@Param("ew") QueryWrapper<OrderProductVO> orderVOQueryWrapper);

    /**
     * 获取商品退款数据
     * @param orderVOQueryWrapper
     * @return
     */
    @Transactional(readOnly = true)
    List<ReturnOrderProductVO> selectAllReturnDrug(@Param("ew") QueryWrapper<OrderProductVO> orderVOQueryWrapper);

}