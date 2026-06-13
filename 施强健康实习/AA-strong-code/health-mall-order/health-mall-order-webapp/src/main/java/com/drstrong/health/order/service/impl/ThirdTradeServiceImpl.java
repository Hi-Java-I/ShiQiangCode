package com.drstrong.health.order.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.order.dao.mybatis.ThirdOmsOrderItemMapper;
import com.drstrong.health.order.dao.mybatis.ThirdOmsOrderMapper;
import com.drstrong.health.order.model.entity.ThirdOmsOrderDO;
import com.drstrong.health.order.model.entity.ThirdOmsOrderItemDO;
import com.drstrong.health.order.remote.outer.plus.WanLiNiuRemotePlus;
import com.drstrong.health.order.service.ThirdTradeService;
import com.drstrong.health.order.utils.BigDecimalUtil;
import com.drstrong.health.third.party.model.deposit.ThirdDepositOrder;
import com.drstrong.health.third.party.model.wanliniu.reponse.WanLiNiuTradeInfoVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description thirdTradeServiceImpl
 * @since 2025/7/8
 */
@Slf4j
@Service
public class ThirdTradeServiceImpl implements ThirdTradeService {

    @Resource
    private ThirdOmsOrderMapper thirdOmsOrderMapper;

    @Resource
    private ThirdOmsOrderItemMapper thirdOmsOrderItemMapper;

    @Resource
    private WanLiNiuRemotePlus wanLiNiuRemotePlus;

    @Override
    public void syncThirdOrderInfo() {
        List<WanLiNiuTradeInfoVO> wanLiNiuTradeInfoVOList = wanLiNiuRemotePlus.batchQueryOrder();
        if (CollectionUtil.isNotEmpty(wanLiNiuTradeInfoVOList)) {
            List<String> tradeNoList = wanLiNiuTradeInfoVOList.stream().map(WanLiNiuTradeInfoVO::getTrade_no).collect(Collectors.toList());
            List<ThirdOmsOrderDO> thirdOmsOrderDOList = thirdOmsOrderMapper.selectList(new LambdaQueryWrapper<ThirdOmsOrderDO>()
                    .in(ThirdOmsOrderDO::getOrderSn, tradeNoList).eq(ThirdOmsOrderDO::getDelFlag, DelFlagEnum.NO.getValue()));
            Map<String, ThirdOmsOrderDO> thirdOmsOrderDOMap = thirdOmsOrderDOList.stream().collect(Collectors.toMap(ThirdOmsOrderDO::getOrderSn, Function.identity()));
            List<String> orderSnList = thirdOmsOrderDOList.stream().map(ThirdOmsOrderDO::getOrderSn).collect(Collectors.toList());
            for (WanLiNiuTradeInfoVO wanLiNiuTradeInfoVO : wanLiNiuTradeInfoVOList) {
                if (!orderSnList.contains(wanLiNiuTradeInfoVO.getTrade_no())) {
                    //插入
                    ThirdOmsOrderDO thirdOmsOrderDO = new ThirdOmsOrderDO();
                    convertToThirdOmsOrderDO(wanLiNiuTradeInfoVO, thirdOmsOrderDO);
                    thirdOmsOrderMapper.insert(thirdOmsOrderDO);
                    if (CollectionUtil.isNotEmpty(wanLiNiuTradeInfoVO.getOrders())) {
                        for (WanLiNiuTradeInfoVO.TradeDetailInfoVO tradeDetailInfoVO : wanLiNiuTradeInfoVO.getOrders()) {
                            ThirdOmsOrderItemDO thirdOmsOrderItemDO = convertToThirdOmsOrderItemDO(wanLiNiuTradeInfoVO, tradeDetailInfoVO);
                            thirdOmsOrderItemMapper.insert(thirdOmsOrderItemDO);
                        }
                    }
                } else {
                    //更新
                    ThirdOmsOrderDO thirdOmsOrderDO = thirdOmsOrderDOMap.get(wanLiNiuTradeInfoVO.getTrade_no());
                    if (Objects.nonNull(thirdOmsOrderDO)) {
                        convertToThirdOmsOrderDO(wanLiNiuTradeInfoVO, thirdOmsOrderDO);
                        thirdOmsOrderDO.setLastSyncTime(LocalDateTime.now());
                        thirdOmsOrderDO.setChangedAt(LocalDateTime.now());
                        thirdOmsOrderMapper.updateById(thirdOmsOrderDO);
                    }
                }
            }
        }
        sendThirdOrder();
    }

    /**
     * 推送三方订单到中宝
     */
    public void sendThirdOrder() {
        //1.获取发货且未推送到中宝的订单
        List<ThirdOmsOrderDO> waitPushOmsOrderDOList = thirdOmsOrderMapper.selectList(new LambdaQueryWrapper<ThirdOmsOrderDO>()
                .eq(ThirdOmsOrderDO::getOrderStatus, 2)
                .eq(ThirdOmsOrderDO::getZbPushStatus, ThirdOmsOrderDO.NOT_PUSH)
                .eq(ThirdOmsOrderDO::getDelFlag, DelFlagEnum.NO.getValue()));
        if (CollectionUtil.isEmpty(waitPushOmsOrderDOList)) {
            log.info("待推送三方的订单为空,结束");
            return;
        }
        Set<String> orderSns = waitPushOmsOrderDOList.stream().map(ThirdOmsOrderDO::getOrderSn).collect(Collectors.toSet());
        log.info("待推送三方的订单:{}", orderSns);
        Map<String, List<ThirdOmsOrderItemDO>> thirdOmsOrderItemDOMap = thirdOmsOrderItemMapper.selectList(new LambdaQueryWrapper<ThirdOmsOrderItemDO>().in(ThirdOmsOrderItemDO::getOrderSn, orderSns)
                .eq(ThirdOmsOrderItemDO::getDelFlag, DelFlagEnum.NO.getValue())).stream().collect(Collectors.groupingBy(ThirdOmsOrderItemDO::getOrderSn));
        //2.订单推送信息组装
        List<ThirdDepositOrder> orderList = waitPushOmsOrderDOList.stream().map(s -> {
            List<ThirdDepositOrder.ThirdDepositOrderDetail> thirdDepositOrderDetailList = thirdOmsOrderItemDOMap.getOrDefault(s.getOrderSn(), Lists.newArrayList()).stream().map(item -> {
                        return ThirdDepositOrder.ThirdDepositOrderDetail.builder()
                                .itemid(item.getSkuId())
                                .goodscode(item.getSkuCode())
                                .amount(BigDecimal.valueOf(item.getQuantity()))
                                .price(BigDecimalUtil.fen2Yuan(item.getProductAmount()))
                                .sums(BigDecimalUtil.fen2Yuan(item.getQuantity() * item.getProductAmount()))
                                .maketime(s.getOrderTime())
                                .build();
                    }
            ).collect(Collectors.toList());
            return ThirdDepositOrder.builder()
                    .billid(s.getOrderId())
                    .billcode(s.getOrderSn())
                    .shopname(s.getShopName())
                    .orderstatus(s.getOrderStatus())
                    .detail(thirdDepositOrderDetailList)
                    .itemcount(thirdDepositOrderDetailList.stream().map(ThirdDepositOrder.ThirdDepositOrderDetail::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add).intValue())
                    .build();
        }).collect(Collectors.toList());
        //3.推送订单到中宝
        if (wanLiNiuRemotePlus.sendThirdOrderRequest(orderList)) {
            //4.更新订单推送状态
            for (ThirdOmsOrderDO thirdOmsOrderDO : waitPushOmsOrderDOList) {
                thirdOmsOrderDO.setZbPushStatus(ThirdOmsOrderDO.ALREADY_PUSH);
                thirdOmsOrderDO.setZbPushTime(LocalDateTime.now());
                thirdOmsOrderDO.setChangedAt(LocalDateTime.now());
                thirdOmsOrderMapper.updateById(thirdOmsOrderDO);
            }
        }
    }

    private void convertToThirdOmsOrderDO(WanLiNiuTradeInfoVO wanLiNiuTradeInfoVO, ThirdOmsOrderDO thirdOmsOrderDO) {
        thirdOmsOrderDO.setOrderId(wanLiNiuTradeInfoVO.getUid());
        thirdOmsOrderDO.setOrderSn(wanLiNiuTradeInfoVO.getTrade_no());
        thirdOmsOrderDO.setUserId(wanLiNiuTradeInfoVO.getBuyer());
        thirdOmsOrderDO.setSourceType(ThirdOmsOrderDO.SOURCETYPE_WANLINIU);
        thirdOmsOrderDO.setOrderStatus(wanLiNiuTradeInfoVO.getProcess_status());
        thirdOmsOrderDO.setShopName(wanLiNiuTradeInfoVO.getShop_name());
        thirdOmsOrderDO.setPayType(wanLiNiuTradeInfoVO.getPay_type());
        thirdOmsOrderDO.setPayTransactionId(wanLiNiuTradeInfoVO.getPay_no());
        thirdOmsOrderDO.setPayTotalAmount(BigDecimalUtil.yuan2Fen(wanLiNiuTradeInfoVO.getReal_payment()));
        thirdOmsOrderDO.setDeliveryAmount(BigDecimalUtil.yuan2Fen(wanLiNiuTradeInfoVO.getPost_fee()));
        thirdOmsOrderDO.setProductTotalAmount(BigDecimalUtil.yuan2Fen(wanLiNiuTradeInfoVO.getReal_payment()));
        if (Objects.nonNull(wanLiNiuTradeInfoVO.getCreate_time())) {
            thirdOmsOrderDO.setOrderTime(LocalDateTime.ofInstant(Instant.ofEpochMilli(wanLiNiuTradeInfoVO.getCreate_time()), ZoneId.systemDefault()));
        }
        if (Objects.nonNull(wanLiNiuTradeInfoVO.getPay_time())) {
            thirdOmsOrderDO.setPaymentTime(LocalDateTime.ofInstant(Instant.ofEpochMilli(wanLiNiuTradeInfoVO.getPay_time()), ZoneId.systemDefault()));
        }
        if (Objects.nonNull(wanLiNiuTradeInfoVO.getSend_time())) {
            thirdOmsOrderDO.setDeliveryTime(LocalDateTime.ofInstant(Instant.ofEpochMilli(wanLiNiuTradeInfoVO.getSend_time()), ZoneId.systemDefault()));
        }
        if (Objects.nonNull(wanLiNiuTradeInfoVO.getEnd_time())) {
            thirdOmsOrderDO.setCompletedTime(LocalDateTime.ofInstant(Instant.ofEpochMilli(wanLiNiuTradeInfoVO.getEnd_time()), ZoneId.systemDefault()));
        }
        thirdOmsOrderDO.setZbPushStatus(ThirdOmsOrderDO.NOT_PUSH);
        thirdOmsOrderDO.setLastSyncTime(LocalDateTime.now());
        thirdOmsOrderDO.setCreatedAt(LocalDateTime.now());
        thirdOmsOrderDO.setChangedAt(LocalDateTime.now());
    }

    private ThirdOmsOrderItemDO convertToThirdOmsOrderItemDO(WanLiNiuTradeInfoVO wanLiNiuTradeInfoVO, WanLiNiuTradeInfoVO.TradeDetailInfoVO tradeDetailInfoVO) {
        return ThirdOmsOrderItemDO.builder()
                .orderSn(wanLiNiuTradeInfoVO.getTrade_no())
                .skuId(tradeDetailInfoVO.getOrder_id())
                .skuCode(tradeDetailInfoVO.getSku_code())
                .skuName(tradeDetailInfoVO.getOln_item_name())
                .masterImageUrl(tradeDetailInfoVO.getItem_image_url())
                .productAmount(BigDecimalUtil.yuan2Fen(tradeDetailInfoVO.getPrice()))
                .quantity(tradeDetailInfoVO.getSize())
                .build();
    }
}
