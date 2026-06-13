package com.drstrong.health.order.facade;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.order.model.dto.OrderInfoBeforePostsaleVO;
import com.drstrong.health.order.model.request.CmsOrderRequest;
import com.drstrong.health.order.model.vo.CmsOrderDetailVO;
import com.drstrong.health.order.model.vo.CmsOrderInfoVO;
import com.drstrong.health.order.model.vo.OrderTypeVO;
import com.drstrong.health.product.model.dto.product.ProductDiscountInfoVO;

import java.util.List;

/**
 * @author huangpeng
 * @description ICmsOperationFacade
 * @since 2024/3/20
 */

public interface ICmsOperationFacade {

    PageResult<CmsOrderInfoVO> pageQueryOrder(CmsOrderRequest cmsOrderRequest);

    List<CmsOrderInfoVO> queryOrderList(CmsOrderRequest cmsOrderRequest);

    CmsOrderDetailVO queryOrderDetail(String orderSn);

    List<OrderTypeVO> getOrderTypeList();

    OrderInfoBeforePostsaleVO getOrderInfoBeforePostsale(String orderSn);

    String getorderDiscountInfo(ProductDiscountInfoVO productDiscountInfoVO, Long discountAmount);

    List<CmsOrderInfoVO> queryOrderListByRecomId(Long recomId);

}
