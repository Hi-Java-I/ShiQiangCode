package com.drstrong.health.order.facade.impl;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.config.OrderConfig;
import com.drstrong.health.order.constants.enums.DelFlagEnum;
import com.drstrong.health.order.constants.enums.InvoiceStatusEnum;
import com.drstrong.health.order.constants.enums.InvoiceTypeEnum;
import com.drstrong.health.order.constants.enums.PayStatusEnum;
import com.drstrong.health.order.facade.IOrderInvoiceFacade;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderInvoiceDO;
import com.drstrong.health.order.model.request.invoice.MaycurInvoiceCallBackRequest;
import com.drstrong.health.order.model.response.invoice.MaycurCallbackResponse;
import com.drstrong.health.order.remote.outer.plus.B2cRemotePlusService;
import com.drstrong.health.order.service.IOrderInvoiceService;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.order.utils.QiWeiMessageUtil;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.third.party.remote.api.invoice.maycur.MaycurRemoteApi;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.groupingBy;

/**
 * @author liuqiuyi
 * @date 2022/8/25 20:07
 */
@Slf4j
@Service
public class OrderInvoiceFacadeImpl implements IOrderInvoiceFacade {
    /**
     * 要查询的订单退款状态
     */
    private static final List<Integer> PAY_STATUS_LIST = Lists.newArrayList(PayStatusEnum.REFUND_PART.getCode(), PayStatusEnum.REFUND_ALL.getCode(), PayStatusEnum.REFUND_ALL_PART.getCode());

    /**
     * 重复开具的正票以 "S" 开头
     */
    public static final String S = "S";

    public static final String MAYCUR_API_CALLBACK_KEY = "MAYCUR:CALLBACK:%s";

    @Resource
    IOrderService orderService;

    @Resource
    IOrderInvoiceService orderInvoiceService;

    @Resource
    OrderConfig orderConfig;

    @Resource
    RedisUtils redisUtils;

    @Resource
    MaycurRemoteApi maycurRemoteApi;

    /**
     * 订单发票开红票
     *
     * @param param 定时任务参数
     * @author liuqiuyi
     * @date 2022/8/25 20:05
     */
    @Override
    public void orderInvoiceRefund(String param) {
        // 默认当前时间往前两小时
        DateTime dateTime = DateUtil.offsetHour(new Date(), -2);
        // 1.查询近两小时内,处于退款状态的订单,并且过滤掉父订单
        LambdaQueryWrapper<OrderDO> queryWrapper = new LambdaQueryWrapper<OrderDO>().
                select(OrderDO::getOrderSn, OrderDO::getId)
                .in(OrderDO::getPayStatus, PAY_STATUS_LIST)
                .ne(OrderDO::getParentOrderSn, "0")
                .ge(OrderDO::getChangedAt, dateTime)
                .eq(OrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
        List<OrderDO> orderDOList = orderService.list(queryWrapper);
        if (CollectionUtils.isEmpty(orderDOList)) {
            log.info("订单开红票定时任务,未找到满足条件的订单,本次订单任务结束!");
            return;
        }
        Set<Long> orderIdList = orderDOList.stream().map(OrderDO::getId).collect(Collectors.toSet());
        // 2.根据订单 id 查询发票信息
        LambdaQueryWrapper<OrderInvoiceDO> invoiceQueryWrapper = new LambdaQueryWrapper<OrderInvoiceDO>().
                select(OrderInvoiceDO::getOrderId, OrderInvoiceDO::getOrderSn, OrderInvoiceDO::getInvoiceType, OrderInvoiceDO::getInvoiceStatus)
                .in(OrderInvoiceDO::getOrderId, orderIdList)
                .eq(OrderInvoiceDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
        Map<Long, List<OrderInvoiceDO>> orderIdInvoiceDOListMap = orderInvoiceService.list(invoiceQueryWrapper).stream().collect(groupingBy(OrderInvoiceDO::getOrderId));
        if (MapUtils.isEmpty(orderIdInvoiceDOListMap)) {
            log.info("订单开红票定时任务,根据订单id未找到发票信息,本次订单任务结束!");
            return;
        }
        // 3.筛选出需要开红票的订单
        Set<String> orderSnList = getNeedRedInvoiceOrderSn(orderDOList, orderIdInvoiceDOListMap);
        // 4.执行开票逻辑
        doApplyRedInvoice(orderSnList);

    }

    @Override
    public void orderInvoiceFailAlarm(String param) {
        Set<String> result = queryFailInvoiceOrderSn(param);
        if (CollectionUtils.isNotEmpty(result)) {
            String orderSnStr = result.stream().collect(Collectors.joining("\n"));
            String message = String.format("截止今日8点，共有%d笔发票状态存在异常，请尽快处理\n\n%s", result.size(), orderSnStr);
            QiWeiMessageUtil.send(Lists.newArrayList(), message, orderConfig.getOrderInvoiceRobot());
        }
    }

    private Set<String> queryFailInvoiceOrderSn(String param) {
        // 获取当前时间
        LocalDateTime currentTime = LocalDateTime.now();
        // 计算当前时间减去48小时后的时间
        LocalDateTime dateTime = currentTime.minus(24, ChronoUnit.HOURS);
        if (CharSequenceUtil.isNotEmpty(param)) {
            dateTime = LocalDateTime.now().minusMinutes(Long.valueOf(param));
        }
        //中药发票
        List<OrderInvoiceDO> invoiceDOList = orderInvoiceService.list(
                new LambdaQueryWrapper<OrderInvoiceDO>()
                        .eq(OrderInvoiceDO::getInvoiceStatus, InvoiceStatusEnum.IN_INVOICE.getCode())
                        .eq(OrderInvoiceDO::getInvoiceType, InvoiceTypeEnum.POSITIVE_INVOICE.getCode())
                        .ge(OrderInvoiceDO::getCreatedAt, LocalDateTime.of(2023, 9, 20, 0, 0))
                        .le(OrderInvoiceDO::getCreatedAt, dateTime)
                        .select(OrderInvoiceDO::getOrderSn, OrderInvoiceDO::getInvoiceStatus)
        );
        Set<String> result = invoiceDOList.stream().map(OrderInvoiceDO::getOrderSn).collect(Collectors.toSet());
        return result;
    }

    @Override
    public void maycurInvoiceCallback(String param) {
        Set<String> keys = new HashSet<>();
        if (CharSequenceUtil.isNotEmpty(param)) {
            keys.add(param);
        } else {
            Set<String> orderSns = queryFailInvoiceOrderSn(String.valueOf(0));
            for (String orderSn : orderSns) {
                //西药订单重新开票前缀S
                if (orderSn.startsWith("S")) {
                    orderSn = orderSn.substring(1);
                }
                String key = String.format(MAYCUR_API_CALLBACK_KEY, orderSn);
                keys.add(key);
            }
        }
        log.info("定时任务扫描回调失败订单,orderSn:{}", String.join(",", keys));
        if (CollectionUtils.isEmpty(keys)) {
            return;
        }
        keys.forEach(key -> {
            Object object = redisUtils.get(key);
            if (ObjectUtil.isNotNull(object)) {
                try {
                    MaycurInvoiceCallBackRequest request = JSONUtil.toBean(String.valueOf(object), MaycurInvoiceCallBackRequest.class);
                    Result<MaycurCallbackResponse> callbackResult = maycurRemoteApi.callback(request);
                    log.info("系统执行每刻回调结果key:{}，callbackResult:{}", key, JSON.toJSONString(callbackResult));
                } catch (Exception e) {
                    log.info("maycurRemoteApi.callback exception,e:{}", e);
                }
            }
        });
    }

    /**
     * 获取需要开红票的订单
     */
    private Set<String> getNeedRedInvoiceOrderSn(List<OrderDO> orderDOList, Map<Long, List<OrderInvoiceDO>> orderIdInvoiceDOListMap) {
        Set<String> orderSnList = Sets.newHashSetWithExpectedSize(8);
        for (OrderDO orderDO : orderDOList) {
            List<OrderInvoiceDO> invoiceDOS = orderIdInvoiceDOListMap.getOrDefault(orderDO.getId(), new ArrayList<>());
            // 只有正票,没有红票,说明是第一次开红票,需要进行处理
            boolean onlyPositiveInvoice = invoiceDOS.stream().allMatch(orderInvoiceDO -> Objects.equals(orderInvoiceDO.getInvoiceType(), InvoiceTypeEnum.POSITIVE_INVOICE.getCode()) &&
                    Objects.equals(orderInvoiceDO.getInvoiceStatus(), InvoiceStatusEnum.INVOICE_SUCCESS.getCode()));
            if (onlyPositiveInvoice) {
                orderSnList.add(orderDO.getOrderSn());
                continue;
            }
            // 有红票,且 orderSn 是 "S" 开头的,说明是第二次开正票之后,又需要开红票的,也需要处理
            String redInvoiceOrderDoStr = S + orderDO.getOrderSn();
            boolean hasRedInvoice = invoiceDOS.stream().anyMatch(orderInvoiceDO -> Objects.equals(orderInvoiceDO.getInvoiceType(), InvoiceTypeEnum.RED_INVOICE.getCode()) &&
                    Objects.equals(orderInvoiceDO.getOrderSn(), redInvoiceOrderDoStr) && Objects.equals(orderInvoiceDO.getInvoiceStatus(), InvoiceStatusEnum.INVOICE_SUCCESS.getCode()));
            if (hasRedInvoice) {
                orderSnList.add(redInvoiceOrderDoStr);
            }
        }
        return orderSnList;
    }

    /**
     * 执行开票逻辑,调用封装好的方法
     */
    private void doApplyRedInvoice(Set<String> orderSnList) {
        if (CollectionUtils.isEmpty(orderSnList)) {
            return;
        }
        log.info("订单开红票定时任务,本次处理的订单为:{}", JSONUtil.toJsonStr(orderSnList));
        orderSnList.forEach(orderSn -> {
            try {
                //每刻申请开红票
                orderInvoiceService.applyMaycurRedInvoice(orderSn);
            } catch (Exception e) {
                if (e instanceof BusinessException) {
                    log.info("订单开红票定时任务,该笔订单不满足开票条件,可能是业务校验未通过!orderSn:{},异常信息为:{}", orderSn, e.getMessage(), e);
                } else {
                    log.error("订单开红票定时任务,开票过程中发生异常,请及时关注!orderSn:{}", orderSn, e);
                }
            }
        });
    }
}
