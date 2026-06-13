package com.naiterui.ehp.bs.cms.modules.oms.service.impl;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.entity.OrderUser;
import com.naiterui.ehp.bs.cms.modules.oms.entity.RefundOrder;
import com.naiterui.ehp.bs.cms.modules.oms.entity.ReturnGoodsOrder;
import com.naiterui.ehp.bs.cms.modules.oms.entity.ReturnGoodsOrderAuditLog;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.OrderUserMapper;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.RefundOrderMapper;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.ReturnGoodsOrderAuditLogMapper;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.ReturnGoodsOrderMapper;
import com.naiterui.ehp.bs.cms.modules.oms.service.IReturnGoodsOrderService;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderUserVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.ReturnGoodsOrderVO;

@Service
public class ReturnGoodsOrderServiceImpl extends ServiceImpl<ReturnGoodsOrderMapper, ReturnGoodsOrder> implements IReturnGoodsOrderService {
    @Autowired
    private ReturnGoodsOrderAuditLogMapper returnGoodsOrderAuditLogMapper;
    @Autowired
    private RefundOrderMapper refundOrderMapper;
    @Autowired
    private OrderUserMapper orderUserMapper;

    @Override
    public PageVO<ReturnGoodsOrderVO> queryPage(PageParamsVO pageParamsVO, ReturnGoodsOrderVO returnGoodsOrder) {
        QueryWrapper<ReturnGoodsOrderVO> entityWrapper = pageParamsVO.getEntityWrapper("t");
        String orderSn = returnGoodsOrder.getOrderSn();
        entityWrapper.eq(StringUtils.isNotBlank(orderSn), "t.order_sn", orderSn);
        String phone = returnGoodsOrder.getPhone();
        entityWrapper.eq(StringUtils.isNotBlank(phone), "u.phone", phone);
        Long userId = returnGoodsOrder.getUserId();
        entityWrapper.eq(userId != null, "u.id", userId);
        Integer status = returnGoodsOrder.getStatus();
        entityWrapper.eq(status != null, "t.status", status);

        Page<ReturnGoodsOrderVO> page = this.baseMapper.getPage(pageParamsVO.getPage(), entityWrapper);
        return PageVO.toPageVo(page);
    }

    @Override
    public List<ReturnGoodsOrderAuditLog> queryAuditLogs(Long orderId) {
        return this.returnGoodsOrderAuditLogMapper.list(orderId);
    }

    @Override
    public ReturnGoodsOrderVO getReturnGoodsOrder(Long orderId) {
        ReturnGoodsOrderVO returnGoodsOrderVO = this.baseMapper.getByOrderId(orderId);
        if (returnGoodsOrderVO == null) {
            return null;
        }
        OrderUserVO orderUserVO = this.orderUserMapper.getOrderIdAndType(orderId, OrderUser.ORDER_TYPE_RETURN_GOODS);
        returnGoodsOrderVO.setOrderUser(orderUserVO);
        return returnGoodsOrderVO;
    }

    @Override
    public RefundOrder getRefundOrder(Long orderId) {
        return this.refundOrderMapper.findByOrderId(orderId);
    }

}
