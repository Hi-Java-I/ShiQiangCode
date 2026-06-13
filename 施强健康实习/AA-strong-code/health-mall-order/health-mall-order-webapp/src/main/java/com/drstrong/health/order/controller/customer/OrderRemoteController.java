package com.drstrong.health.order.controller.customer;

import com.drstrong.health.common.dto.prescription.MedicationDealDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.SettlementDataRequest;
import com.drstrong.health.common.request.prescription.MallPrescriptionReq;
import com.drstrong.health.common.response.SettlementDataResponse;
import com.drstrong.health.order.model.dto.OrderChinesePrescriptionDetailDTO;
import com.drstrong.health.order.model.dto.OrderDeliveryDTO;
import com.drstrong.health.order.model.dto.OrderInfoDTO;
import com.drstrong.health.order.model.dto.OrderItemDTO;
import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;
import com.drstrong.health.order.model.entity.OrderCombineDO;
import com.drstrong.health.order.model.request.AgreementOrderReq;
import com.drstrong.health.order.model.request.order.QueryOrderExtendRequest;
import com.drstrong.health.order.model.response.order.AgreementDeliveryInfoVO;
import com.drstrong.health.order.model.response.order.OrderExtendResponse;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.order.remote.api.order.OrderRemoteApi;
import com.drstrong.health.order.service.*;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.*;

/**
 * @author
 */
@Validated
@RestController
@RequestMapping("/inner/order/public")
@Slf4j
@Api(value = "订单对外提供通用接口")
public class OrderRemoteController implements OrderRemoteApi {

    @Resource
    IOrderService orderService;

    @Resource
    IOrderCombineService combineService;

    @Resource
    IOrderBusinessService orderBusinessService;

    @Resource
    private IOrderReceiverService orderReceiverService;

    @Resource
    private OmsOrderSkuIncentivePolicyService omsOrderSkuIncentivePolicyService;

    @Resource
    private OrderPrescriptionInstanceService orderPrescriptionInstanceService;

    @Resource
    private IOrderItemPrescriptionService orderItemPrescriptionService;

    @Override
    public List<OrderInfoDTO> getOrderByPrescriptionId(Long prescriptionId, Integer prescriptionType) {
        log.info("invoke getOrderByPrescriptionId prescriptionId:{},prescriptionType:{}", prescriptionId, prescriptionType);
        return orderService.getOrderByPrescriptionId(prescriptionId, prescriptionType);
    }


    @Override
    public List<OrderInfoDTO> getOrderByInstanceSnList(Set<String> instanceSnList) {
        log.info("invoke getOrderByInstanceSnList instanceSnList:{}", instanceSnList);
        return orderService.getOrderByInstanceSnList(instanceSnList);
    }

    @Override
    public List<OrderInfoDTO> getOrderByPrescriptionIds(List<Long> prescriptionIds, Integer prescriptionType) {
        log.info("invoke getOrderByPrescriptionIds prescriptionId:{},prescriptionType:{}", prescriptionIds, prescriptionType);
        return orderService.getChineseOrderInfos(prescriptionIds, prescriptionType);
    }


    @Override
    public String getB2COrderSnByCombineOrderSn(String combineOrderSn) {
        log.info("invoke getB2COrderSnByCombineOrderSn combineOrderSn:{}", combineOrderSn);
        OrderCombineDO orderCombineDO = combineService.getByCombineOrderSn(combineOrderSn);
        if (Objects.nonNull(orderCombineDO)) {
            return orderCombineDO.getB2cOrderSn();
        }
        return null;
    }

    @Override
    public String getMallOrderSnByCombineOrderSn(String combineOrderSn) {
        log.info("invoke getMallOrderSnByCombineOrderSn combineOrderSn:{}", combineOrderSn);
        OrderCombineDO orderCombineDO = combineService.getByCombineOrderSn(combineOrderSn);
        if (Objects.nonNull(orderCombineDO)) {
            return orderCombineDO.getMallOrderSn();
        }
        return null;
    }

    @Override
    public String getCombineOrderSnSnByOrderSn(String orderSn) {
        log.info("invoke getCombineOrderSnSnByOrderSn orderSn:{}", orderSn);
        return combineService.getCombineOrderSnSnByOrderSn(orderSn);
    }

    @Override
    public List<RecomMaxEndTimeVO> getDueAtUcPatientIdListByDoctorId(Long doctorId) {
        log.info("invoke getDueAtUcPatientIdListByDoctorId doctorId:{}", doctorId);
        return orderService.getDueAtUcPatientIdListByDoctorId(doctorId);
    }

    @Override
    public List<RecomMaxEndTimeVO> batchGetDueAtUcPatientIdListByDoctorIds(Set<Long> doctorIds) {
        log.info("invoke batchGetDueAtUcPatientIdListByDoctorIds doctorIds:{}", doctorIds);
        return orderService.batchGetDueAtUcPatientIdListByDoctorIds(doctorIds);
    }

    @Override
    public List<RecomMaxPayTimeVO> batchGetRecomOrderMaxPayTime(Set<Long> doctorIds, String beginDate, String endDate) {
        log.info("invoke batchGetRecomOrderMaxPayTime doctorIds={}, beginDate={}, endDate={}", doctorIds, beginDate, endDate);
        return orderService.batchGetRecomOrderMaxPayTime(doctorIds, beginDate, endDate);
    }

    @Override
    public List<OrderChinesePrescriptionDetailDTO> getChinesePrescriptionInfo(Long prescriptionId) {
        return orderService.getChinesePrescriptionInfo(prescriptionId);
    }

    @Override
    public void updatePayTypeByOrderSn(String orderSn, Integer payType) {
        log.info("商城订单修改支付方式参数：orderSn:{},payType:{}", orderSn, payType);
        orderService.updatePayTypeByOrderSn(orderSn, payType);
    }

    @Override
    public Result<OrderExtendResponse> queryOrderExtend(QueryOrderExtendRequest queryOrderExtendRequest) {
        return Result.success(combineService.queryOrderExtend(queryOrderExtendRequest));
    }

    /**
     * 兼容新接口初次上线进行蓝绿测试,之后可以直接使用 OrderRemoteController#queryOrderExtend(com.drstrong.health.order.model.request.order.QueryOrderExtendRequest)
     *
     * @author liuqiuyi
     * @date 2023/2/23 19:20
     */
    @PostMapping({"/query/order/extend/blue-green"})
    public Result<OrderExtendResponse> blueGreenQueryOrderExtend(@RequestBody RouteCallbackRequest<QueryOrderExtendRequest> callbackRequest) {
        return Result.success(combineService.queryOrderExtend(callbackRequest.getRequest()));
    }

    @Override
    public Result<List<OrderDeliveryDTO>> selectOrderDeliveryDTOList(Date dateFrom, Date dateTo) {
        log.info("selectOrderDeliveryDTOList dateFrom:{} , dateTo:{}", dateFrom, dateTo);
        return Result.success(orderService.selectOrderDeliveryDTOList(dateFrom, dateTo));
    }

    @Override
    public List<MedicationDealDTO> getInitMedicationChineseOrderListByDate(String startDate, String endDate) {
        log.info("invoke getInitMedicationChineseOrderListByDate startDate:{}, endDate:{}", startDate, endDate);
        return orderService.getInitMedicationChineseOrderListByDate(startDate, endDate);
    }

    /**
     * 查询虚拟父订单表,且B2c订单不为空
     *
     * @author liuqiuyi
     * @date 2024/2/18 13:55
     */
    @Override
    public Result<Set<String>> getCombineOrderSnByB2cOrderNotNull(LocalDateTime dateStart, LocalDateTime dateEnd, Integer orderStatus) {
        return Result.success(combineService.getCombineOrderSnByB2cOrderNotNull(dateStart, dateEnd, orderStatus));
    }

    /**
     * 根据处方ID获取订单售后状态信息
     *
     * @param healthPrescriptionIds
     * @return
     */
    @Override
    public Result<Map<Long, Integer>> getHealthPrescriptionPostSaleStatusInfo(List<Long> healthPrescriptionIds) {
        return Result.success(orderService.getHealthPrescriptionPostSaleStatusInfo(healthPrescriptionIds));
    }

    /**
     * 根据订单ID查询订单明细信息
     *
     * @param orderId
     * @return
     */
    @Override
    public Result<List<OrderItemDetailVO>> getOrderItemListByOrderId(Long orderId) {
        return Result.success(orderService.getOrderItemListByOrderId(orderId));
    }

    /**
     * 根据订单明细ID查询订单明细信息
     *
     * @param orderItemId
     * @return
     */
    @Override
    public Result<OrderItemDetailVO> getOrderItemByOrderItemId(Long orderItemId) {
        return Result.success(orderService.getOrderItemByOrderItemId(orderItemId));
    }

    /**
     * 根据订单ID获取订单类型
     *
     * @param orderId
     * @return
     */
    @Override
    public Result<Integer> getOrderTypeByOrderId(Long orderId) {
        return Result.success(orderService.getOrderTypeByOrderItemId(orderId));
    }

    /**
     * 获取时间段内的处方和类型信息
     *
     * @param startDate
     * @param endDate
     * @return
     */
    @Override
    public Result<List<MedicationDealDTO>> getInitMedicationWesternOrderListByDate(String startDate, String endDate) {
        return Result.success(orderService.getInitMedicationWesternOrderListByDate(startDate, endDate));
    }

    /**
     * 根据订单支付时间筛选医生患者信息
     *
     * @return
     */
    @Override
    public Result<List<PatientOrderVO>> getOrderInfoByPatientIdAndOrderTime(List<Long> ucPatientIdList, Integer orderType, Date startDate, Date endDate) {
        return Result.success(orderService.getOrderInfoByPatientIdAndOrderTime(ucPatientIdList, orderType, startDate, endDate));
    }

    /**
     * 根据患者和医生ID获取最新订单时间
     *
     * @return
     */
    @Override
    public Result<Date> getNewestOrderTimeByUserId(Long ucPatientId, Long doctorId, Integer orderType) {
        return Result.success(orderService.getNewestOrderTimeByUserId(ucPatientId, doctorId, orderType));
    }

    @Override
    public Result<List<PatientOrderVO>> getOrderInfoByOrderTime(Date startDate, Date endDate) {
        return Result.success(orderService.getOrderInfoByOrderTime(startDate, endDate));
    }

    /**
     * 根据订单编号获取同层级所有子订单的 item 信息
     * <p/>如果传入的是父订单编号,返回所有子订单的item
     * <p/>如果传入的是子订单编号,则先找父订单,在获取父订单所有子订单的item
     *
     * @author liuqiuyi
     * @date 2024/5/25 16:21
     */
    @Override
    public Result<List<OrderItemDTO>> getAllOrderItemBySubOrderSn(String orderSn) {
        return Result.success(orderService.getAllOrderItemBySubOrderSn(orderSn));
    }

    /**
     * 获取协定方待发货的订单数量
     *
     * @param agreementOrderReq
     * @return
     */
    @Override
    public Result<List<AgreementDeliveryInfoVO>> getAgreementDeliveryInfo(AgreementOrderReq agreementOrderReq) {
        return Result.success(orderService.getAgreementDeliveryInfo(agreementOrderReq));
    }

    @Override
    public Result<List<AgreementDeliveryInfoVO>> getOnlyDeliveryMsg(AgreementOrderReq agreementOrderReq) {
        return Result.success(orderService.getOnlyDeliveryMsg(agreementOrderReq));
    }

    @Override
    public Result<SettlementDataResponse> getSettlementData(SettlementDataRequest request) {
        return Result.success(orderService.getSettlementData(request));
    }

    @Override
    public Result<List<Long>> getCartItemIdList(@RequestBody List<MallPrescriptionReq> mallPrescriptionReqList) {
        return Result.success(orderService.getCartItemIdList(mallPrescriptionReqList));
    }

    @Override
    public Result<List<OrderCartItemVO>> getCartItemInfo(@RequestBody List<MallPrescriptionReq> mallPrescriptionReqList) {
        return Result.success(orderService.getCartItemInfo(mallPrescriptionReqList));
    }

    @Override
    public Result<List<OrderCartItemVO>> getNotBuyCartItemInfo(Long ucUserId) {
        return Result.success(orderService.getNotBuyCartItemInfo(ucUserId));
    }

    @Override
    public Result<Void> onlineSignMedicationCyclePlan(List<String> orderSnList) {
        orderBusinessService.handleSignedOnlineMedicationCyclePlanBatch(orderSnList);
        return Result.success();
    }

    @Override
    public Result<Map<Long, Long>> getLastShippingIdByUcPatientIdList(List<Long> ucPatientIdList) {
        return Result.success(orderReceiverService.getLastShippingIdByUcPatientIdList(ucPatientIdList));
    }

    @Override
    public Result<List<OmsOrderSkuIncentivePolicyDO>> listPolicyByInstanceSns(Set<String> instanceSns) {
        log.info("invoke listPolicyByInstanceSns instanceSns.size:{}, instanceSns={}", instanceSns, instanceSns);
        List<OmsOrderSkuIncentivePolicyDO> result = omsOrderSkuIncentivePolicyService.listPolicyByInstanceSns(instanceSns);
        log.info("invoke listPolicyByInstanceSns instanceSns.size={}, result.size={}, instanceSns={}", instanceSns, result.size(), instanceSns);
        return Result.success(result);
    }

    @Override
    public Result<Void> associatOrderSignMsgId(String orderSn, String msgId) {
        orderService.associatOrderSignMsgId(orderSn, msgId);
        return Result.success();
    }


    @Override
    public Result<List<OrderPrescriptionInstanceVO>> listOrderPrescriptionByInstanceSns(List<String> instanceSns) {
        List<OrderPrescriptionInstanceVO> result = orderPrescriptionInstanceService.queryByInstanceSns(instanceSns);
        return Result.success(result);
    }

    @Override
    public Result<List<OrderReceiptedVO>> listReceiptedByInstanceSns(List<String> instanceSns) {
        List<OrderReceiptedVO> result = orderItemPrescriptionService.listReceiptedByInstanceSns(instanceSns);
        return Result.success(result);
    }
}
