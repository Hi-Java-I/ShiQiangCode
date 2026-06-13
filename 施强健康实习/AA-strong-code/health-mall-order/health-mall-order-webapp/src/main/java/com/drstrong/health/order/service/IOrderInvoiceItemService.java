package com.drstrong.health.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.order.model.entity.OrderInvoiceDO;
import com.drstrong.health.order.model.entity.OrderInvoiceItemDO;
import com.drstrong.health.order.model.request.invoice.InvoiceCallbackRequest;
import com.drstrong.health.order.model.response.invoice.NuonuoResponse;
import com.drstrong.health.order.model.vo.InvoiceButtonVO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 订单电子发票相关服务
 *
 * @author mybatis plus generator
 * @since 2021-12-25
 */
@Service
public interface IOrderInvoiceItemService extends IService<OrderInvoiceItemDO> {

}
