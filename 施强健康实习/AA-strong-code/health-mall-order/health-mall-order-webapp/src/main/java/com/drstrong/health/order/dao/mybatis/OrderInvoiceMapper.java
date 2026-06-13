package com.drstrong.health.order.dao.mybatis;

import cn.strong.mybatis.plus.extend.CustomBaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderInvoiceDO;
import com.drstrong.health.order.model.request.OrderAgreementInvoiceRequest;
import com.drstrong.health.order.model.request.OrderInvoiceDetailRequest;
import com.drstrong.health.order.model.vo.OrderAgreementInvoiceVO;
import com.drstrong.health.order.model.vo.OrderInvoiceDetailVO;
import com.drstrong.health.product.model.entity.activty.ActivityPackageInfoEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 订单电子发票相关mapper
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-25
 */
public interface OrderInvoiceMapper extends CustomBaseMapper<OrderInvoiceDO> {

    Page<OrderAgreementInvoiceVO> pageQueryOrderAgreementInvoiceVO(Page<OrderAgreementInvoiceVO> entityPage, @Param("orderAgreementInvoiceRequest") OrderAgreementInvoiceRequest orderAgreementInvoiceRequest);

    List<OrderAgreementInvoiceVO> queryOrderAgreementInvoiceVOList(@Param("orderAgreementInvoiceRequest") OrderAgreementInvoiceRequest orderAgreementInvoiceRequest);

    Page<OrderInvoiceDetailVO> pageQueryOrderInvoiceDetailVO(Page<OrderInvoiceDetailVO> entityPage, @Param("orderInvoiceDetailRequest") OrderInvoiceDetailRequest orderInvoiceDetailRequest);

    List<OrderInvoiceDetailVO> queryOrderInvoiceDetailVOList(@Param("orderInvoiceDetailRequest") OrderInvoiceDetailRequest orderInvoiceDetailRequest);
}
