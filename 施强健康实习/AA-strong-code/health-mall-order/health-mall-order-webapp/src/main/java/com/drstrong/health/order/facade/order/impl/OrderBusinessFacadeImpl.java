package com.drstrong.health.order.facade.order.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.facade.order.IOrderBusinessFacade;
import com.drstrong.health.order.facade.order.IOrderCoreFacade;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderPrescriptionDO;
import com.drstrong.health.order.model.old.prescription.CartPrescriptionDTO;
import com.drstrong.health.order.model.request.CreateOrderRequest;
import com.drstrong.health.order.model.request.order.OrderConfirmReq;
import com.drstrong.health.order.model.vo.OrderConfirmResultVO;
import com.drstrong.health.order.model.vo.OrderPrescriptionDetailVO;
import com.drstrong.health.order.service.IOrderPrescriptionService;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.order.service.cart.ShopCartService;
import com.drstrong.health.order.utils.QiWeiMessageUtil;
import com.drstrong.health.order.utils.RedisKeyUtils;
import com.drstrong.health.product.model.response.result.BusinessException;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单业务facade
 * <p/> 不包含订单查询逻辑
 *
 * @author liuqiuyi
 * @date 2023/11/1 10:35
 */
@Slf4j
@Service
public class OrderBusinessFacadeImpl implements IOrderBusinessFacade {

    @Resource
    private IOrderCoreFacade orderCoreFacade;

    @Resource
    private ShopCartService shopCartService;

    @Resource
    private IOrderPrescriptionService orderPrescriptionService;

    @Resource
    private IOrderService orderService;

    @Resource
    private QiWeiMessageUtil qiWeiMessageUtil;

    /**
     * 下单开关 【新收入模式增加,后期可删除】
     */
    @Value("${new.income.order.switch:true}")
    private Boolean newIncomeOrderSwitch;

    /**
     * 订单结算
     *
     * @param orderConfirmReq
     * @return
     */
    @Override
    public OrderConfirmResultVO orderConfirm(OrderConfirmReq orderConfirmReq, Boolean flag) {
        log.info("start invoke orderConfirm param:{}", JSON.toJSONString(orderConfirmReq));
        //校验购物车和获取处方信息
        CartPrescriptionDTO cartPrescriptionDTO = shopCartService.getPrescriptionInfoByCartIds(Sets.newHashSet(orderConfirmReq.getCartItemIdList()));
        //确认订单
        OrderConfirmResultVO orderConfirmResultVO = orderCoreFacade.orderConfirm(UserUtil.getUserId(), orderConfirmReq, cartPrescriptionDTO, flag);
        log.info("end invoke orderConfirm orderConfirmResultVO:{}", JSON.toJSONString(orderConfirmResultVO));
        return orderConfirmResultVO;
    }

    /**
     * 提交订单
     *
     * @param createOrderRequest
     * @return
     */
    @Override
    public String createOrder(CreateOrderRequest createOrderRequest) {
        log.info("提交订单接口，参数为：{}", JSONUtil.toJsonStr(createOrderRequest));
        if (!newIncomeOrderSwitch) {
            throw new BusinessException("系统维护中,请稍后再试～");
        }
        try {


            OrderConfirmReq orderConfirmReq = OrderConfirmReq.builder()
                    .shippingInfoId(createOrderRequest.getShippingInfoId())
                    .cartItemIdList(createOrderRequest.getCartItemIdList())
                    .build();


            //调用预拆单接口
            OrderConfirmResultVO orderConfirmResultVO = this.orderConfirm(orderConfirmReq, Boolean.FALSE);
            if (!orderConfirmResultVO.getCanSubmitOrder()) {
                throw new BusinessException("订单无法创建,请确认订单信息!");
            }
            if (createOrderRequest.getTotalAmount() != orderConfirmResultVO.getPayTotalAmount().intValue()) {
                throw new BusinessException("订单信息存在变更,请确认订单信息!");
            }
            return this.createOrder(createOrderRequest, orderConfirmResultVO, UserUtil.getUserId());
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("订单创建出现异常", e);
            //企微告警
            qiWeiMessageUtil.sendQwMessage(null, QiWeiMessageUtil.CREATE_ORDER_FAILED, UserUtil.getUserId().toString(), createOrderRequest.getCartItemIdList().toString());
            throw new BusinessException("订单创建出现异常,请通知客服处理!");
        }
    }

    /**
     * 提交订单
     *
     * @param createOrderRequest
     * @return
     */
    @Dlock(prefix = RedisKeyUtils.ORDER_SUBMIT_LOCK, name = "'createOrder:'+#userId", waitTime = 0, leaseTime = 3)
    public String createOrder(CreateOrderRequest createOrderRequest, OrderConfirmResultVO orderConfirmResultVO, Long userId) {
        Map<Integer, List<OrderPrescriptionDetailVO>> businessTypeAndOrderPrescriptionDetailVOSMap = orderConfirmResultVO.getOrderPrescriptionDetailVOList().stream().collect(Collectors.groupingBy(OrderPrescriptionDetailVO::getRecommendType));
        businessTypeAndOrderPrescriptionDetailVOSMap.forEach((businessType, orderPrescriptionDetailVOS) -> {
            List<OrderPrescriptionDO> orderPrescriptionDOS = orderPrescriptionService.findByBusinessIdsAndType(orderPrescriptionDetailVOS.stream().map(OrderPrescriptionDetailVO::getRecommendId).collect(Collectors.toSet()), businessType);
            if (CollectionUtil.isNotEmpty(orderPrescriptionDOS)) {
                List<OrderDO> orderList = orderService.findByOrderSnList(orderPrescriptionDOS.stream().map(OrderPrescriptionDO::getOrderParentSn).collect(Collectors.toList()));
                List<OrderDO> orderDOS = orderList.stream().filter(s -> !OrderStatusEnum.CANCELED.getCode().equals(s.getOrderStatus())).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(orderDOS)) {
                    throw new BusinessException("订单请勿重复提交");
                }
            }
        });
        if (Boolean.FALSE.equals(orderConfirmResultVO.getCanSubmitOrder())) {
            throw new BusinessException("订单无法提交");
        }
        return orderCoreFacade.createOrder(orderConfirmResultVO, createOrderRequest, userId);
    }

}
