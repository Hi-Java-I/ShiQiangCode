package com.drstrong.health.order.facade.impl;

import cn.hutool.core.util.StrUtil;
import cn.strong.common.exception.ParamValiateException;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.order.constants.enums.DelFlagEnum;
import com.drstrong.health.order.facade.IOrder2WareFacade;
import com.drstrong.health.order.model.entity.OrderReceiverDO;
import com.drstrong.health.order.service.IOrderReceiverService;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.ware.model.deposit.OrderPrescriptionVo;
import com.drstrong.health.ware.model.deposit.OrderReceiverVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @ClassName: Order2WareFacadeImpl
 * @Author:fant
 * @Description: 订单给库存提供的远程接口的facade实现类
 * @Date:Create in 20:23 2021/12/23
 * @version: v1.0
 */
@Slf4j
@Component
public class Order2WareFacadeImpl implements IOrder2WareFacade {
    @Resource
    private IOrderService orderService;

    @Autowired
    private IOrderReceiverService orderReceiverService;

    @Override
    public void updateOrderPushStatus(String orderSn, Integer pushResult) {
        if (StrUtil.isBlank(orderSn)) {
            throw new ParamValiateException("订单编号不能为空");
        }
        if (null == pushResult) {
            throw new ParamValiateException("推送结果状态不能为空");
        }
        if (OrderConstant.PUSH_SUCCEED.equals(pushResult)) {
            orderService.pushThirdStoreSuccess(orderSn, null);
        } else {
            orderService.pushThirdStoreFail(orderSn, null);
        }
    }

    @Override
    public List<OrderPrescriptionVo> getPrescriptionInfo(List<String> orderParentSns, Integer businessType, Long supplierId) {
        return orderService.getPrescriptionInfo(orderParentSns,businessType,supplierId);
    }

    @Override
    public OrderReceiverVo getReceiverInfo(String orderSn) {
        QueryWrapper<OrderReceiverDO> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderReceiverDO::getOrderSn, orderSn).eq(OrderReceiverDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
        OrderReceiverDO orderReceiver = orderReceiverService.getOne(qw);
        Ensure.that(orderReceiver).isNotNull().orThrowBusinessException("收货人信息异常！");
        OrderReceiverVo orderReceiverVo = new OrderReceiverVo();
        BeanUtils.copyProperties(orderReceiver, orderReceiverVo);
        return orderReceiverVo;
    }

    @Override
    public void updateParentOrderStatus(String orderParentSn, Integer afterStatus) {
        orderService.updateParentOrderStatus(orderParentSn,afterStatus);
    }

}
