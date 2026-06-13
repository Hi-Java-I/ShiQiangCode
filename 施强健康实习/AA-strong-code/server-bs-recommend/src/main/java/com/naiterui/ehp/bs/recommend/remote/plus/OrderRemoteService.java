package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.prescription.MedicationDealDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.dto.OrderInfoDTO;
import com.drstrong.health.order.model.request.AgreementOrderReq;
import com.drstrong.health.order.model.request.OrderInfoByRecomIdReq;
import com.drstrong.health.order.model.request.cart.CartInfoRequest;
import com.drstrong.health.order.model.request.cart.DeleteMedicationCartRequest;
import com.drstrong.health.order.model.response.cart.CartInfoResponse;
import com.drstrong.health.order.model.response.order.AgreementDeliveryInfoVO;
import com.drstrong.health.order.model.vo.OrderItemDetailVO;
import com.drstrong.health.order.model.vo.OrderLogisticsInfoVO;
import com.drstrong.health.order.model.vo.OrderReceiptedVO;
import com.drstrong.health.order.model.vo.OrderStatusVO;
import com.drstrong.health.order.remote.api.cart.ShopCartRemoteApi;
import com.drstrong.health.order.remote.api.order.Order2AssistantRemoteApi;
import com.drstrong.health.order.remote.api.order.OrderLogisticsRemoteApi;
import com.drstrong.health.order.remote.api.order.OrderRemoteApi;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author huangpeng
 * @description OrderRemoteService 订单服务远程接口
 * @since 2024/1/3
 */
@Service
@Slf4j
public class OrderRemoteService {

    @Resource
    private ShopCartRemoteApi shopCartRemoteApi;

    @Resource
    private OrderRemoteApi orderRemoteApi;

    @Resource
    private OrderLogisticsRemoteApi orderLogisticsRemoteApi;

    @Resource
    private Order2AssistantRemoteApi order2AssistantRemoteApi;

    /**
     * 清除购物车已过期且已求药的处方
     *
     * @param recomId
     */
    public void deleteCartItemByRecomId(Long recomId) {
        if (Objects.isNull(recomId)) {
            return;
        }
        try {
            shopCartRemoteApi.deleteCartItemByRecomId(recomId);
        } catch (Exception e) {
            log.error("invoke OrderRemoteService.deleteCartItemByRecomId error,recomId:{}", recomId);
        }
    }

    public void batchDeleteCartItem(List<Long> businessIds, Integer businessType, Long ucUserId) {
        if (CollUtil.isEmpty(businessIds)) {
            return;
        }
        try {
            DeleteMedicationCartRequest request = new DeleteMedicationCartRequest();
            request.setBusinessIdList(businessIds);
            request.setBusinessType(businessType);
            request.setUserId(ucUserId);
            shopCartRemoteApi.batchDeleteCartItem(request);
        } catch (Exception e) {
            log.error("invoke OrderRemoteService.batchDeleteCartItem error,businessIds:{},businessType:{},ucUserId:{}", businessIds, businessType, ucUserId);
        }
    }

    /**
     * 根据处方ID获取订单状态信息
     *
     * @param recomIds
     * @return
     */
    public List<OrderStatusVO> getOrderInfoByRecomId(Set<Long> recomIds, Integer bussinessType) {
        if (CollectionUtils.isEmpty(recomIds)) {
            return Lists.newArrayList();
        }
        try {
            OrderInfoByRecomIdReq orderInfoByRecomIdReq = OrderInfoByRecomIdReq.builder().recomIds(recomIds).bussinessType(bussinessType).build();
            Result<List<OrderStatusVO>> result = order2AssistantRemoteApi.getOrderInfoByRecomIdList(orderInfoByRecomIdReq);
            if (Objects.isNull(result) || !result.isSuccess()) {
                throw new BusinessException("invoke OrderRemoteService.getOrderInfoByRecomId error");
            } else {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("invoke OrderRemoteService.getOrderInfoByRecomId error,recomIds:{}", recomIds);
        }
        return Lists.newArrayList();
    }

    /**
     * 获取订单物流信息
     *
     * @param orderIdList
     * @return
     */
    public List<OrderLogisticsInfoVO> getOrderlogisticsDetailInfoList(List<Long> orderIdList) {
        if (CollectionUtils.isEmpty(orderIdList)) {
            return Lists.newArrayList();
        }
        try {
            Result<List<OrderLogisticsInfoVO>> result = orderLogisticsRemoteApi.getOrderlogisticsDetailInfoList(orderIdList);
            if (Objects.isNull(result) || !result.isSuccess()) {
                throw new BusinessException("invoke OrderRemoteService.getOrderlogisticsDetailInfoList error");
            } else {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("invoke OrderRemoteService.getOrderlogisticsDetailInfoList error,orderIdList:{}", orderIdList);
        }
        return Lists.newArrayList();
    }

    /**
     * 根据处方ID获取订单售后状态信息
     *
     * @param healthPrescriptionIds
     * @return
     */
    public Map<Long, Integer> getHealthPrescriptionPostSaleStatusInfo(List<Long> healthPrescriptionIds) {
        if (CollectionUtils.isEmpty(healthPrescriptionIds)) {
            return Maps.newHashMap();
        }
        try {
            Result<Map<Long, Integer>> result = orderRemoteApi.getHealthPrescriptionPostSaleStatusInfo(healthPrescriptionIds);
            if (Objects.isNull(result) || !result.isSuccess()) {
                throw new BusinessException("invoke OrderRemoteService.getHealthPrescriptionPostSaleStatusInfo error");
            } else {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("invoke OrderRemoteService.getHealthPrescriptionPostSaleStatusInfo error,healthPrescriptionIds:{}", healthPrescriptionIds);
        }
        return Maps.newHashMap();
    }

    /**
     * 根据订单ID查询订单明细信息
     *
     * @param orderId
     * @return
     */
    public List<OrderItemDetailVO> getOrderItemListByOrderId(Long orderId) {
        if (Objects.isNull(orderId)) {
            return Lists.newArrayList();
        }
        try {
            Result<List<OrderItemDetailVO>> result = orderRemoteApi.getOrderItemListByOrderId(orderId);
            if (Objects.isNull(result) || !result.isSuccess()) {
                throw new BusinessException("invoke OrderRemoteService.getOrderItemListByOrderId error");
            } else {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("invoke OrderRemoteService.getOrderItemListByOrderId error,orderId:{}", orderId);
        }
        return Lists.newArrayList();
    }

    /**
     * 根据订单ID查询订单明细信息
     *
     * @param orderItemId
     * @return
     */
    public OrderItemDetailVO getOrderItemByOrderItemId(Long orderItemId) {
        if (Objects.isNull(orderItemId)) {
            return null;
        }
        try {
            Result<OrderItemDetailVO> result = orderRemoteApi.getOrderItemByOrderItemId(orderItemId);
            if (Objects.isNull(result) || !result.isSuccess()) {
                throw new BusinessException("invoke OrderRemoteService.getOrderItemByOrderItemId error");
            } else {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("invoke OrderRemoteService.getOrderItemByOrderItemId error,orderItemId:{}", orderItemId);
        }
        return null;
    }

    /**
     * 根据订单ID获取订单类型
     *
     * @param orderId
     * @return
     */
    public Integer getOrderTypeByOrderId(Long orderId) {
        if (Objects.isNull(orderId)) {
            return null;
        }
        try {
            Result<Integer> result = orderRemoteApi.getOrderTypeByOrderId(orderId);
            if (Objects.isNull(result) || !result.isSuccess()) {
                throw new BusinessException("invoke OrderRemoteService.getOrderTypeByOrderId error");
            } else {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("invoke OrderRemoteService.getOrderTypeByOrderId error,orderId:{}", orderId);
        }
        return null;
    }

    /**
     * 获取时间段内的处方和类型信息
     *
     * @param startDate
     * @return
     */
    public List<MedicationDealDTO> getInitMedicationWesternOrderListByDate(String startDate, String endDate) {
        if (Objects.isNull(startDate) || Objects.isNull(endDate)) {
            return Lists.newArrayList();
        }
        try {
            Result<List<MedicationDealDTO>> result = orderRemoteApi.getInitMedicationWesternOrderListByDate(startDate, endDate);
            if (Objects.isNull(result) || !result.isSuccess()) {
                throw new BusinessException("invoke OrderRemoteService.getInitMedicationWesternOrderListByDate error");
            } else {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("invoke OrderRemoteService.getInitMedicationWesternOrderListByDate error,startDate:{},endDate:{}", startDate, endDate);
        }
        return Lists.newArrayList();
    }

    /**
     * 获取协定方发货信息
     *
     * @param agreementOrderReq
     * @return
     */
    public List<AgreementDeliveryInfoVO> getAgreementDeliveryInfo(AgreementOrderReq agreementOrderReq) {
        log.info("invoke OrderRemoteService.getAgreementDeliveryInfo agreementOrderReq:{}", JSONObject.toJSON(agreementOrderReq));
        if (Objects.isNull(agreementOrderReq) || CollectionUtil.isEmpty(agreementOrderReq.getAgreementInfoList())) {
            return Lists.newArrayList();
        }
        try {
            Result<List<AgreementDeliveryInfoVO>> result = orderRemoteApi.getAgreementDeliveryInfo(agreementOrderReq);
            if (Objects.isNull(result) || !result.isSuccess()) {
                throw new BusinessException("invoke OrderRemoteService.getAgreementDeliveryInfo error");
            } else {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("invoke OrderRemoteService.getAgreementDeliveryInfo error,agreementOrderReq:{}", JSONObject.toJSON(agreementOrderReq));
        }
        return Lists.newArrayList();
    }

    /**
     * 只获取协定方发货信息
     *
     * @param agreementOrderReq
     * @return
     */
    public List<AgreementDeliveryInfoVO> getOnlyDeliveryMsg(AgreementOrderReq agreementOrderReq) {
        if (Objects.isNull(agreementOrderReq) || CollectionUtil.isEmpty(agreementOrderReq.getAgreementInfoList())) {
            return Lists.newArrayList();
        }
        try {
            Result<List<AgreementDeliveryInfoVO>> result = orderRemoteApi.getOnlyDeliveryMsg(agreementOrderReq);
            if (Objects.isNull(result) || !result.isSuccess()) {
                throw new BusinessException("invoke OrderRemoteService.getOnlyDeliveryMsg error");
            } else {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("invoke OrderRemoteService.getOnlyDeliveryMsg error,agreementOrderReq:{}", JSONObject.toJSON(agreementOrderReq));
        }
        return Lists.newArrayList();
    }

    /**
     * 根据处方Id+处方类型获取订单状态
     * @param recomSns  处方 Id集合
     * @param bussinessTypeList  处方状态
     * @return  订单集合
     */
    public List<OrderStatusVO> getOrderInfoByRecomIdAndBussType(List<String> recomSns, List<Integer> bussinessTypeList) {
        try {
            Result<List<OrderStatusVO>> response = order2AssistantRemoteApi.getOrderInfoByRecomIdAndBussType(recomSns, bussinessTypeList);
            log.info("通过处方获取订单状态信息-入参recomSns:{}，bussinessTypeList：{}，返参：{}", recomSns, bussinessTypeList, JSON.toJSONString(response));
            if (response != null && response.isSuccess() && Objects.nonNull(response.getData())) {
                return response.getData();
            } else {
                return Collections.emptyList();
            }
        } catch (Exception e) {
            log.error("[health-mall-order服务调用异常:getOrderInfoByRecomIdAndBussType]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * 根据instanceSnList查询对应的订单信息
     *
     * @param instanceSnList
     * @return
     */
    public List<OrderInfoDTO> getOrderByInstanceSnList(Set<String> instanceSnList) {
        log.info("invoke OrderRemoteService.getOrderByInstanceSnList instanceSnList:{}", instanceSnList);
        if (CollectionUtil.isEmpty(instanceSnList)) {
            return Lists.newArrayList();
        }
        try {
            List<OrderInfoDTO> result = orderRemoteApi.getOrderByInstanceSnList(instanceSnList);
            if (Objects.isNull(result)) {
                throw new BusinessException("invoke OrderRemoteService.getOrderByInstanceSnList error");
            } else {
                log.info("invoke OrderRemoteService.getOrderByInstanceSnList success:{}", JSONObject.toJSONString(result));
                return result;
            }
        } catch (Exception e) {
            log.info("invoke OrderRemoteService.getOrderByInstanceSnList error, instanceSnList:{}", instanceSnList);

        }
        return Lists.newArrayList();
    }

    public List<CartInfoResponse> getCartInfo(@RequestBody CartInfoRequest cartInfoRequest) {
        log.info("invoke OrderRemoteService.getCartInfo cartInfoRequest:{}", JSONObject.toJSONString(cartInfoRequest));
        try {
            Result<List<CartInfoResponse>> result = shopCartRemoteApi.getCartInfo(cartInfoRequest);
            if (Objects.isNull(result) || !result.isSuccess()) {
                throw new BusinessException("invoke OrderRemoteService.getCartInfo error");
            } else {
                log.info("invoke OrderRemoteService.getCartInfo success:{}", JSONObject.toJSONString(result));
                return result.getData();
            }
        } catch (Exception e) {
            log.error("invoke OrderRemoteService.getCartInfo error, e:", e);
        }
        return Lists.newArrayList();
    }

    /**
     * 订单关联签收IM msgId
     * @param orderSn
     * @param msgId
     */
    public void associatOrderSignMsgId(String orderSn, String msgId) {
        try {
            Result<Void> response = orderRemoteApi.associatOrderSignMsgId(orderSn, msgId);
            log.info("订单关联签收IM msgId-入参orderSn:{}，msgId：{}，返参：{}", orderSn, msgId, JSON.toJSONString(response));
            if (Objects.isNull(response) || !response.isSuccess()) {
                throw new BusinessException("invoke orderRemoteApi.associatOrderSignMsgId error");
            }
        } catch (Exception e) {
            log.error("[订单关联签收IM msgId调用异常:associatOrderSignMsgId]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<OrderReceiptedVO> listReceiptedByInstanceSns(@RequestBody List<String> instanceSns){
        log.info("listReceiptedByInstanceSns instanceSns:{}", instanceSns);
        try {
            Result<List<OrderReceiptedVO>> result = orderRemoteApi.listReceiptedByInstanceSns(instanceSns);
            log.info("listReceiptedByInstanceSns 返参：{}", JSON.toJSONString(result));
            return Optional.ofNullable(result).map(Result::getData).orElse(Lists.newArrayList());
        } catch (Exception e) {
            log.error("invoke OrderRemotePlus listReceiptedByInstanceSns an error occurred!", e);
            return Lists.newArrayList();
        }
    }
}
