package com.drstrong.health.order.third.supplier;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.order.constants.enums.LogisticsCompanyEnum;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.dao.mysql.DepositOrderInfoDO;
import com.drstrong.health.order.factory.OrderSupplierOperateFactory;
import com.drstrong.health.order.model.entity.LogisticsOrderDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.service.IDepositOrderInfoService;
import com.drstrong.health.order.service.ILogisticsOrderService;
import com.drstrong.health.order.service.IOrderOperateHistoryService;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.order.service.impl.OrderBusinessServiceImpl;
import com.drstrong.health.ware.constants.TianJiangOrderStatus;
import com.drstrong.health.ware.enums.SupplierEnum;
import com.drstrong.health.ware.enums.SupplierNewEnum;
import com.drstrong.health.ware.model.deposit.DepositParamVo;
import com.drstrong.health.ware.model.deposit.OrderPrescriptionVo;
import com.drstrong.health.ware.model.response.Success;
import com.drstrong.health.ware.model.result.ResultVO;
import com.drstrong.health.ware.remote.api.DepositRemoteApi;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 天江的订单操作 service
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/29
 */
@Slf4j
@Service
public class TianJiangOrderOperateServiceImpl implements IOrderSupplierOperate {

    @Resource
    private IOrderService orderService;

    @Resource
    private DepositRemoteApi depositRemoteApi;

    @Resource
    private IOrderOperateHistoryService orderOperateHistoryService;

    @Resource
    private ILogisticsOrderService logisticsOrderService;

    @Resource
    private OrderBusinessServiceImpl orderBusinessService;

    @Resource
    private IDepositOrderInfoService depositOrderInfoService;

    @Resource
    private OrderSupplierOperateFactory orderSupplierOperateFactory;

    private static final String OPERATOR = SupplierEnum.TIANJIANG_SUPPLIER.getValue();

    /**
     * 中药顺丰
     */
    private static final Long CHINESE_SF = 4L;

    /**
     * 中药邮政
     */
    private static final Long CHINESE_YZ = 5L;

    /**
     * 供应商类型
     */
    @Override
    public SupplierNewEnum getSupplierEnum() {
        return SupplierNewEnum.TIAN_JIANG;
    }

    /**
     * 上传订单到供应商(仅中药订单)
     */
    @Override
    public void uploadOrder(List<OrderDO> orderDOList) {
        if (CollectionUtil.isEmpty(orderDOList)) {
            return;
        }
        IOrderSupplierOperate orderSupplierOperate = orderSupplierOperateFactory.getOrderSupplierOperate(getSupplierEnum().getCode());
        for (OrderDO orderDO : orderDOList) {
            orderSupplierOperate.sendOrderRequest(orderDO, null);
        }
    }

    /**
     * 执行订单推送三方的流程
     *
     * @param orderDO
     * @param storeAgencyMap
     * @author liuqiuyi
     * @date 2024/3/27 20:32
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendOrderRequest(OrderDO orderDO, Map<Long, Long> storeAgencyMap) throws BusinessException {
        List<OrderPrescriptionVo> orderPrescriptionVo = orderService.getPrescriptionInfo(orderDO);
        if (CollectionUtil.isEmpty(orderPrescriptionVo)) {
            return;
        }
        orderPrescriptionVo.forEach(prescriptionVo -> {
            // 修改订单状态为推送中
            orderService.pushing(orderDO.getOrderSn(), null);

            String orderSn = orderDO.getOrderSn();
            try {
                //调用三方接口同步信息
                Integer code = depositRemoteApi.prescriptionUpload(prescriptionVo);
                log.info("天江处方上传，orderSn：{}，code：{}", prescriptionVo.getOrderParentSn(), code);
                if (code != 0) {
                    log.error("天江处方上传接口失败，orderSn={}", orderSn);
                    throw new com.drstrong.health.common.exception.BusinessException("调用天江推送订单失败");
                }
                /**
                 * 订单推送成功：
                 *  1.保存三方进销存订单信息(oms_deposit_order_info)
                 *  2.订单状态变更： 订单推送中 -- > 订单推送成功 (oms_order)
                 *  3.库存变更: 扣减库存预占，增加库存占用(mq --> ware)
                 *  4.父订单状态修改
                 */
                DepositOrderInfoDO depositOrderInfoDO = DepositOrderInfoDO.builder()
                        .orderId(orderDO.getId())
                        .orderSn(orderDO.getOrderSn())
                        .storeId(orderDO.getStoreId())
                        .orderStatus(DepositOrderInfoDO.confirm_status)
                        .createdBy(getSupplierEnum().getName())
                        .changedBy(getSupplierEnum().getName())
                        .build();
                depositOrderInfoService.save(depositOrderInfoDO);
                orderService.pushThirdStoreSuccess(orderSn, null);
            } catch (Exception e) {
                /**
                 * 订单推送失败：
                 *  1.订单状态变更： 订单推送中 -- > 订单推送失败
                 *  等待下次定时任务推送
                 */
                log.error("发送天江进销存处方订单异常,orderSn:{}", orderDO.getOrderSn(), e);
                orderService.pushThirdStoreFail(orderSn, null);
            }
        });
    }

    /**
     * 定时任务同步订单状态
     *
     * @author liuqiuyi
     * @date 2022/8/19 17:39
     */
    @Override
    public void syncOrderStatus(List<OrderDO> orderDOList) {
    }

    /**
     * 手动更新物流信息(CMS)
     */
    @Override
    public ResultVO<Void> manualUpdateOrderLogistics(OrderDO order, Long userId, String userName) {
        String orderSn = order.getOrderSn();
        OrderPrescriptionVo orderPrescriptionVo = orderService.getPrescriptionInfo(Lists.newArrayList(order.getParentOrderSn()), PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode(), order.getSupplierId()).get(0);
        DepositParamVo depositParamVo = new DepositParamVo();
        depositParamVo.setBusinessIds(orderPrescriptionVo.getBusinessId().toString());
        List<Success> successes = depositRemoteApi.prescriptionStatusQuery(depositParamVo, orderPrescriptionVo.getHospitalId());
        if (CollectionUtil.isEmpty(successes)) {
            log.error("天江处方查询失败，订单：{}，处方：{}", orderSn, orderPrescriptionVo.getBusinessId());
            return ResultVO.failed(OPERATOR + "更新物流信息失败");
        }
        Success sec = successes.get(0);
        log.info("天江物流查询结果：{}", JsonUtils.toJSONString(sec));
        if (OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode().equals(order.getOrderSubStatus()) || OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED.getCode().equals(order.getOrderSubStatus())) {
            //走定时任务确认订单逻辑
            try {
                confirmTjOrderStatus(order, sec);
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "更新物流信息成功。原物流公司无，原物流单号无");
                return ResultVO.success();
            } catch (Exception e) {
                log.error("天江同步处方信息异常 orderId:{}", order, e);
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "更新物流信息失败,供应商同步处方信息异常");
                return ResultVO.failed(OPERATOR + "更新物流信息失败");
            }
        } else {
            //走更新物流信息逻辑
            LogisticsOrderDO logisticsOrder = logisticsOrderService.getLogisticsOrderByOrderSn(orderSn);
            String deliveryId = sec.getExpress_num();
            if (StringUtils.isEmpty(deliveryId)) {
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "更新物流信息失败。供应商未返回物流信息");
                return ResultVO.failed("更新物流信息失败");
            }
            Long logisticsCompanyId = getTjLogisticsCompanyId(sec);
            boolean flag = logisticsOrder.getDeliveryId().equals(deliveryId) && logisticsOrder.getLogisticsCompanyId().equals(logisticsCompanyId);
            if (flag) {
                log.info("天江物流信息无更新,订单编号为:{}", order.getOrderSn());
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "天江更新物流信息成功。但物流信息无更新");
            } else {
                orderOperateHistoryService.updateLogisticsOrder(deliveryId, logisticsCompanyId, logisticsOrder);
                String logisticsName = LogisticsCompanyEnum.getNameById(logisticsOrder.getLogisticsCompanyId());
                String content = "天江更新物流信息成功,原物流公司" + logisticsName + "，原物流单号" + logisticsOrder.getDeliveryId();
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, content);
                orderBusinessService.reFreshLogisticsByOrder(Collections.singletonList(order));
            }
            return ResultVO.success();
        }
    }

    /**
     * 天江单个确认订单逻辑
     */
    private void confirmTjOrderStatus(OrderDO order, Success s) {
        if (TianJiangOrderStatus.AUDIT_COMPLETE.getStatus().equals(s.getNote_status())) {
            /* 已接单 */
            if (OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode().equals(order.getOrderSubStatus())) {
                //更改订单状态 --> 已接单
                orderService.pushPharmacyReceivedSuccess(order.getOrderSn(), null);
            }
        } else if (TianJiangOrderStatus.SHIPPING.getStatus().equals(s.getNote_status())) {
            /* 已发货 */
            String deliveryId = s.getExpress_num();
            Long companyId;
            if ("shunfeng".equals(s.getExpress_cop())) {
                companyId = LogisticsCompanyEnum.TCM_SF.getId();
            } else {
                companyId = LogisticsCompanyEnum.EMS.getId();
            }
            //更改订单状态,已发货
            if (OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode().equals(order.getOrderSubStatus())) {
                orderService.pushPharmacyReceivedSuccess(order.getOrderSn(), null);
            } else if (OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED.getCode().equals(order.getOrderSubStatus())) {
                orderService.pharmacyShipped(order.getOrderSn(), deliveryId, companyId);
            }
        } else {
            log.error("天江处方查询，orderId:{},处方状态:{}", order.getId(), s.getNote_status());
        }
    }

    /**
     * 天江物流公司转换
     */
    private Long getTjLogisticsCompanyId(Success s) {
        Long companyId;
        if ("shunfeng".equals(s.getExpress_cop())) {
            companyId = CHINESE_SF;
        } else {
            companyId = CHINESE_YZ;
        }
        return companyId;
    }

}
