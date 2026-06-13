package com.drstrong.health.order.dao.mybatis;

import cn.strong.mybatis.plus.extend.CustomBaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.order.model.dto.OrderItemDTO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.model.request.financial.FinancialRequest;
import com.drstrong.health.order.model.response.financial.FinancialBuyFreightResponse;
import com.drstrong.health.order.model.response.financial.FinancialBuyItemResponse;
import com.drstrong.health.order.model.response.financial.FinancialResponse;
import org.apache.ibatis.annotations.Param;

import javax.validation.Valid;
import java.util.Collection;
import java.util.List;

/**
 * <p>
 * 订单中的单个商品明细表，保存下单商品快照信息 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
public interface OrderItemMapper extends CustomBaseMapper<OrderItemDO> {

    List<OrderItemDTO> findOrderItemDTOByOrderSn(@Param("orderSn") String orderSn);

    /**
     * 【财务报表】-【购买明细】-【分页搜索】
     */
    Page<FinancialBuyItemResponse> buyItemPage(@Param("request") FinancialRequest request, Page<FinancialBuyItemResponse> page);

    /**
     * 【财务报表】-【购买明细】-【导出数据】
     */
    List<FinancialBuyItemResponse> buyItemList(@Param("request") FinancialRequest request);

    /**
     * 【财务报表】-【购买运费】-【分页搜索】
     */
    Page<FinancialBuyFreightResponse> buyFreightPage(@Param("request") FinancialRequest request, Page<FinancialBuyFreightResponse> page);

    /**
     * 【财务报表】-【购买运费】-【导出数据】
     */
    List<FinancialBuyFreightResponse> buyFreightList(@Param("request") FinancialRequest request);

    /**
     * 通过订单号过滤数据
     */
    List<FinancialResponse> getFinancialResponseByOrderSns(@Param("request") FinancialRequest request, @Param("orderSns") Collection<String> orderSns);
}
