package com.drstrong.health.order.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.log.api.LogFacade;
import com.drstrong.health.log.vo.HealthLogVO;
import com.drstrong.health.order.config.LogisticsCompanyProperties;
import com.drstrong.health.order.constants.enums.LogisticsCompanyEnum;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.factory.OrderSupplierOperateFactory;
import com.drstrong.health.order.model.bo.LogisticsZbCallBackBO;
import com.drstrong.health.order.model.deposit.LogisticsCompanyBO;
import com.drstrong.health.order.model.entity.LogisticsOrderDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.vo.LogisticOperateLogResponse;
import com.drstrong.health.order.remote.outer.plus.SupplierRemotePlusService;
import com.drstrong.health.order.service.ILogisticsOrderService;
import com.drstrong.health.order.service.IOrderOperateHistoryService;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.order.service.LogisticCompanyService;
import com.drstrong.health.order.utils.QiWeiMessageUtil;
import com.drstrong.health.ware.model.response.SupplierInfoResponse;
import com.drstrong.health.ware.model.result.ResultVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RefreshScope
public class LogisticCompanyServiceImpl implements LogisticCompanyService {

    @Resource
    private IOrderService orderService;

    @Resource
    private ILogisticsOrderService logisticsOrderService;

    @Resource
    private LogisticsCompanyProperties logisticsCompanyProperties;

    @Resource
    private LogFacade logFacade;

    @Resource
    private IOrderOperateHistoryService orderOperateHistoryService;

    @Resource
    private OrderSupplierOperateFactory orderSupplierOperateFactory;

    @Resource
    SupplierRemotePlusService supplierRemotePlusService;

    @Resource
    private QiWeiMessageUtil qiWeiMessageUtil;

    private static final String LOGISTICS_UPDATE = "手动更新物流";

    private static final String operator = "桐庐中药房";

    /**
     * CMS手动更新物流信息
     *
     * @param orderSn
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<Void> updateLogistics(String orderSn, Long userId, String userName) {
        //子订单状态为25、27、31的允许更新物流信息
        List<Integer> allowStatus = Arrays.asList(OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode(),
                OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED.getCode(),
                OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_LOGISTICS.getCode());
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        if (orderDO == null || !allowStatus.contains(orderDO.getOrderSubStatus())) {
            throw new BusinessException("手动更新物流，状态不符合");
        }
        // 查询供应商编码,因为不同环境供应商 id 是错乱的
        SupplierInfoResponse supplierInfoResponse = supplierRemotePlusService.queryByIdOrCode(orderDO.getSupplierId(), null);
        return orderSupplierOperateFactory.getOrderSupplierOperate(supplierInfoResponse.getSupplierCode()).manualUpdateOrderLogistics(orderDO, userId, userName);
    }

    /**
     * 中宝回调更新物流信息
     *
     * @param logisticsZbCallBackBO
     */
    @Override
    public void callBack(LogisticsZbCallBackBO logisticsZbCallBackBO) {
        String oldDeliveryId = logisticsZbCallBackBO.getOldDeliveryId();
        String orderSn = logisticsZbCallBackBO.getId();
        OrderDO order = orderService.findByOrderSn(orderSn);
        if (order == null) {
            log.error("中宝回调订单不存在->{}", orderSn);
            throw new BusinessException("中宝回调订单不存在");
        }
        // 如果订单状态不是推送成功，或者不是待收货，不处理
        if (ObjectUtil.notEqual(order.getOrderSubStatus(), OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode()) &&
                ObjectUtil.notEqual(order.getOrderSubStatus(), OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED.getCode()) &&
                ObjectUtil.notEqual(order.getOrderStatus(), OrderStatusEnum.WAIT_RECEIVING.getCode())) {
            // 接企业微信报警机器人
            qiWeiMessageUtil.sendQwMessage(null, QiWeiMessageUtil.CALLBACK_ORDER_NOT_MATCHING, orderSn, String.valueOf(order.getOrderSubStatus()));
            log.error("中宝回调订单状态不符，当前订单编号为：{}，订单子状态为：{}", orderSn, order.getOrderSubStatus());
            throw new BusinessException("中宝回调订单状态不符");
        }
        // 如果订单状态是 25 或 27，需要触发同步一次订单状态
        if (ObjectUtil.equal(order.getOrderSubStatus(), OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode()) ||
                ObjectUtil.equal(order.getOrderSubStatus(), OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED.getCode()) ) {
            // 查询供应商编码,因为不同环境供应商 id 是错乱的
            Map<Long, String> supplierIdCodeMap = supplierRemotePlusService.getSupplierCodeToMap(Sets.newHashSet(order.getSupplierId()));
            orderSupplierOperateFactory.getOrderSupplierOperate(supplierIdCodeMap.get(order.getSupplierId())).syncOrderStatus(Lists.newArrayList(order));
            log.info("中宝物流回调时，订单未发货，手动同步订单状态完成，当前订单编号为：{}", orderSn);
        }
        //更新/保存物流信息
        LogisticsOrderDO logisticsOrder = logisticsOrderService.getLogisticsOrderByOrderSn(orderSn);
        String companyCode = logisticsZbCallBackBO.getCompanyCode();
        String deliveryId = logisticsZbCallBackBO.getDeliveryId();
        Long logisticsCompanyId = getZbLogisticsCompanyId(StringUtils.isEmpty(companyCode) ? null : Long.valueOf(companyCode), deliveryId);
        if (Objects.nonNull(logisticsOrder)) {
            if (oldDeliveryId.equals(logisticsOrder.getDeliveryId())) {
                orderOperateHistoryService.updateLogisticsOrder(deliveryId, logisticsCompanyId, logisticsOrder);
                // 新增一条日志记录：物流信息变更成功。原快递公司：{快递公司}，原快递单号：{快递单号}
                log.info("物流信息变更成功。原快递公司：{}，原快递单号：{}", LogisticsCompanyEnum.getNameById(logisticsOrder.getLogisticsCompanyId()), logisticsOrder.getDeliveryId());
                orderOperateHistoryService.saveChangeHistory(order, "物流信息变更成功。原快递公司：" + LogisticsCompanyEnum.getNameById(logisticsOrder.getLogisticsCompanyId())
                        + "，原快递单号：" + logisticsOrder.getDeliveryId());
                log.info("物流信息变更成功。新快递公司：{}，新快递单号：{}", LogisticsCompanyEnum.getNameById(logisticsCompanyId), deliveryId);
            } else {
                // 接企业微信报警机器人
                qiWeiMessageUtil.sendQwMessage(null, QiWeiMessageUtil.CALLBACK_LOGISTICS_NOT_MATCHING, orderSn);
                log.error("原物流信息不匹配->{}", orderSn);
                throw new BusinessException("原物流信息不匹配");
            }
        } else {
            orderOperateHistoryService.saveLogisticsOrder(order.getId(), order.getOrderSn(), deliveryId, logisticsCompanyId, operator);
            log.info("物流信息新增成功。新快递公司：{}，新快递单号：{}", LogisticsCompanyEnum.getNameById(logisticsCompanyId), deliveryId);
        }
    }

    @Override
    public void gspCallBack(LogisticsZbCallBackBO logisticsZbCallBackBO) {
        String orderSn = logisticsZbCallBackBO.getId();
        OrderDO order = orderService.findByOrderSn(orderSn);
        if (order == null) {
            log.error("GSP回调订单不存在->{}", orderSn);
            throw new BusinessException("GSP回调订单不存在");
        }
        // 如果订单状态不是推送成功，或者不是待收货，不处理
        if (ObjectUtil.notEqual(order.getOrderSubStatus(), OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode()) &&
                ObjectUtil.notEqual(order.getOrderSubStatus(), OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED.getCode()) &&
                ObjectUtil.notEqual(order.getOrderStatus(), OrderStatusEnum.WAIT_RECEIVING.getCode())) {
            // 接企业微信报警机器人
            qiWeiMessageUtil.sendQwMessage(null, QiWeiMessageUtil.CALLBACK_ORDER_NOT_MATCHING, orderSn, String.valueOf(order.getOrderSubStatus()));
            log.error("GSP回调订单状态不符，当前订单编号为：{}，订单子状态为：{}", orderSn, order.getOrderSubStatus());
            throw new BusinessException("GSP回调订单状态不符");
        }
        // 如果订单状态是 25 或 27，需要触发同步一次订单状态
        if (ObjectUtil.equal(order.getOrderSubStatus(), OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode()) ||
                ObjectUtil.equal(order.getOrderSubStatus(), OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED.getCode()) ) {
            // 查询供应商编码,因为不同环境供应商 id 是错乱的
            Map<Long, String> supplierIdCodeMap = supplierRemotePlusService.getSupplierCodeToMap(Sets.newHashSet(order.getSupplierId()));
            orderSupplierOperateFactory.getOrderSupplierOperate(supplierIdCodeMap.get(order.getSupplierId())).syncOrderStatus(Lists.newArrayList(order));
            log.info("GSP物流回调时，订单未发货，手动同步订单状态完成，当前订单编号为：{}", orderSn);
        }
        //更新/保存物流信息
        LogisticsOrderDO logisticsOrder = logisticsOrderService.getLogisticsOrderByOrderSn(orderSn);
        String companyCode = logisticsZbCallBackBO.getCompanyCode();
        String deliveryId = logisticsZbCallBackBO.getDeliveryId();
        Long logisticsCompanyId = getZbLogisticsCompanyId(StringUtils.isEmpty(companyCode) ? null : Long.valueOf(companyCode), deliveryId);
        if (Objects.nonNull(logisticsOrder)) {
            // 原先有物流信息，进行修改
            log.info("物流信息变更成功。原快递公司：{}，原快递单号：{}", LogisticsCompanyEnum.getNameById(logisticsOrder.getLogisticsCompanyId()), logisticsOrder.getDeliveryId());
            orderOperateHistoryService.updateLogisticsOrder(deliveryId, logisticsCompanyId, logisticsOrder);
            // 新增一条日志记录：物流信息变更成功。原快递公司：{快递公司}，原快递单号：{快递单号}
            orderOperateHistoryService.saveChangeHistory(order, "物流信息变更成功。原快递公司：" + LogisticsCompanyEnum.getNameById(logisticsOrder.getLogisticsCompanyId())
                    + "，原快递单号：" + logisticsOrder.getDeliveryId());
            log.info("物流信息变更成功。新快递公司：{}，新快递单号：{}", LogisticsCompanyEnum.getNameById(logisticsCompanyId), deliveryId);
        } else {
            // 原先没有物流信息，新增
            orderOperateHistoryService.saveLogisticsOrder(order.getId(), order.getOrderSn(), deliveryId, logisticsCompanyId, operator);
            log.info("物流信息新增成功。新快递公司：{}，新快递单号：{}", LogisticsCompanyEnum.getNameById(logisticsCompanyId), deliveryId);
        }
    }

    /**
     * 获取订单物流日志
     *
     * @param orderSn
     * @return
     */
    @Override
    public List<LogisticOperateLogResponse> getLogs(String orderSn) {
        Result<List<HealthLogVO>> listResult = logFacade.queryLogEntry(LOGISTICS_UPDATE, orderSn);
        List<HealthLogVO> data = listResult.getData();
        List<LogisticOperateLogResponse> result = data.stream().map(d -> {
            LogisticOperateLogResponse logisticOperateLogResponse = new LogisticOperateLogResponse();
            logisticOperateLogResponse.setOperateName(d.getCreatedBy());
            logisticOperateLogResponse.setOperateTime(d.getCreatedAt());
            logisticOperateLogResponse.setOperateStatus(d.getContentMaps().get("operateStatus"));
            logisticOperateLogResponse.setOperateContent(d.getContentMaps().get("operateContent"));
            return logisticOperateLogResponse;
        }).collect(Collectors.toList());
        result.sort(Comparator.comparing(LogisticOperateLogResponse::getOperateTime).reversed());
        return result;
    }

    /**
     * 中宝回调包含公司ID
     *
     * @param expressUnit
     * @param deliveryId
     * @return
     */
    private Long getZbLogisticsCompanyId(Long expressUnit, String deliveryId) {
        List<LogisticsCompanyBO> companys = logisticsCompanyProperties.getCompanys();
        Map<Long, Long> map = companys.stream().collect(Collectors.toMap(LogisticsCompanyBO::getExpressUnit, LogisticsCompanyBO::getCompanyId));
        return map.getOrDefault(expressUnit, this.getLogisticsCompanyIdDef(deliveryId));
    }

    /**
     * 中宝回调不包含公司ID
     *
     * @param deliveryId
     * @return
     */
    private Long getLogisticsCompanyIdDef(String deliveryId) {
        if (org.apache.commons.lang3.StringUtils.isBlank(deliveryId) || deliveryId.startsWith(LogisticsCompanyEnum.SF.getTag())) {
            return LogisticsCompanyEnum.SF.getId(); // 顺丰
        }
        if (deliveryId.startsWith(LogisticsCompanyEnum.JD.getTag())) {
            return LogisticsCompanyEnum.JD.getId(); // 京东
        } else {
            return LogisticsCompanyEnum.EMS.getId(); // 邮政
        }
    }
}
