package com.naiterui.ehp.bs.cms.modules.oms.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.oms.vo.*;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/10/15
 * @Description:
 */
@DS(DsName.EHP)
public interface OrderDrugMapper extends BaseMapper<OrderDrugVO> {
    /**
     * 获取商品数据
     * @param entityWrapper
     * @return
     */
    @Transactional(readOnly = true)
    Page<OrderDrugVO> selectDrugPage(@Param("page") IPage<OrderConsultVO> page, @Param("ew") Wrapper<OrderDrugVO> entityWrapper);



    /**
     * 获取退货商品数据
     * @param entityWrapper
     * @return
     */
    @Transactional(readOnly = true)
    Page<ReturnOrderDrugVO> selectReturnDrugPage(@Param("page") IPage<OrderConsultVO> page, @Param("ew") Wrapper<OrderDrugVO> entityWrapper);

    /**
     * 获取商品数据
     * @param entityWrapper
     * @return
     */
    @Transactional(readOnly = true)
    List<OrderDrugVO> selectAllDrug(@Param("ew") Wrapper<OrderDrugVO> entityWrapper);
    /**
     * 获取商品数据
     * @param entityWrapper
     * @return
     */
    @Transactional(readOnly = true)
    List<ReturnOrderDrugVO> selectAllReturnDrug(@Param("ew") Wrapper<OrderDrugVO> entityWrapper);

    Page<FeightIncomeVO> selectFeightIncome(IPage<Object> page,@Param("ew")  QueryWrapper<FeightParamVO> feightWrapper);
    List<FeightIncomeVO> getFeightIncome( @Param("ew")QueryWrapper<FeightParamVO> feightWrapper);
    List<FeightRefundVO> getFeightRefund( @Param("ew")QueryWrapper<FeightParamVO> feightParam);
    Page<FeightRefundVO> selectFeightRefund(IPage<Object> page,@Param("ew")  QueryWrapper<FeightParamVO> orderVOQueryWrapper);
}