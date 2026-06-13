package com.naiterui.ehp.bs.cms.modules.oms.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.entity.RefundOrder;
import com.naiterui.ehp.bs.cms.modules.oms.entity.ReturnGoodsOrder;
import com.naiterui.ehp.bs.cms.modules.oms.entity.ReturnGoodsOrderAuditLog;
import com.naiterui.ehp.bs.cms.modules.oms.vo.ReturnGoodsOrderVO;

/**
 * <pre>
 *
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-02-19 13:42
 * @since 1.0.0
 */
public interface IReturnGoodsOrderService extends IService<ReturnGoodsOrder> {

    PageVO<ReturnGoodsOrderVO> queryPage(PageParamsVO pageParamsVO, ReturnGoodsOrderVO returnGoodsOrder);

    List<ReturnGoodsOrderAuditLog> queryAuditLogs(Long orderId);

    ReturnGoodsOrderVO getReturnGoodsOrder(Long orderId);

    RefundOrder getRefundOrder(Long orderId);
}
