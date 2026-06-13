package com.drstrong.health.order.remote.api.order;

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
import com.drstrong.health.order.model.request.AgreementOrderReq;
import com.drstrong.health.order.model.request.order.QueryOrderExtendRequest;
import com.drstrong.health.order.model.response.order.AgreementDeliveryInfoVO;
import com.drstrong.health.order.model.response.order.OrderExtendResponse;
import com.drstrong.health.order.model.vo.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author zkp
 * @projectName health-mall-order
 * @createTime 2022/09/01 21:25
 */
@FeignClient(value = "health-mall-order", path = "/inner/order/public")
public interface OrderRemoteApi {

    /**
     * 根据处方 id 获取订单信息（目前仅支持中药）
     *
     * @param prescriptionId
     * @param prescriptionType
     * @return
     */
    @ApiImplicitParams({
            @ApiImplicitParam(name = "prescriptionId", value = "处方id", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "prescriptionType", value = "处方类型 1-西药 2-中药", paramType = "query", dataType = "Integer")
    })
    @GetMapping("/getOrderByPrescriptionId")
    List<OrderInfoDTO> getOrderByPrescriptionId(@RequestParam("prescriptionId") Long prescriptionId, @RequestParam("prescriptionType") Integer prescriptionType);

    /**
     * 根据处方 SN 获取订单信息
     * @param instanceSnList
     * @return
     */
    @PostMapping("/getOrderByInstanceSnList")
    List<OrderInfoDTO> getOrderByInstanceSnList(@RequestBody Set<String> instanceSnList);


    /**
     * 根据处方id批量获取订单信息
     *
     * @param prescriptionIds
     * @param prescriptionType
     * @return
     */
    @PostMapping("/getOrderByPrescriptionIds")
    List<OrderInfoDTO> getOrderByPrescriptionIds(@RequestBody List<Long> prescriptionIds, @RequestParam("prescriptionType") Integer prescriptionType);


    /**
     * 根据虚拟父订单获取B2C订单号
     *
     * @param combineOrderSn
     * @return
     */
    @GetMapping("/getB2COrderSnByCombineOrderSn")
    String getB2COrderSnByCombineOrderSn(@RequestParam("combineOrderSn") String combineOrderSn);

    @GetMapping("/getMallOrderSnByCombineOrderSn")
    String getMallOrderSnByCombineOrderSn(@RequestParam("combineOrderSn") String combineOrderSn);


    @GetMapping("/getCombineOrderSnSnByOrderSn")
    String getCombineOrderSnSnByOrderSn(@RequestParam("orderSn") String orderSn);


    /**
     * 根据医生老id获取用药到期患者ucId
     *
     * @param doctorId
     * @return
     */
    @GetMapping("/getDueAtUcPatientIdListByDoctorId")
    List<RecomMaxEndTimeVO> getDueAtUcPatientIdListByDoctorId(@RequestParam("doctorId") Long doctorId);

    @PostMapping("/batchGetDueAtUcPatientIdListByDoctorIds")
    List<RecomMaxEndTimeVO> batchGetDueAtUcPatientIdListByDoctorIds(@RequestBody Set<Long> doctorIds);

    /**
     * 批量获取中药处方订单的最大支付时间
     *
     * @param doctorIds 医生ids
     * @param beginDate 开始日期
     * @param endDate   结束日期
     * @return {@link List}<{@link RecomMaxPayTimeVO}>
     */
    @PostMapping("/batchGetRecomMaxPayTime")
    List<RecomMaxPayTimeVO> batchGetRecomOrderMaxPayTime(@RequestBody Set<Long> doctorIds,
                                                         @RequestParam("beginDate") String beginDate,
                                                         @RequestParam("endDate") String endDate);


    /**
     * 根据处方id 获取处方订单药材详情
     *
     * @param prescriptionId
     * @return
     */
    @PostMapping("/getChinesePrescriptionInfo")
    List<OrderChinesePrescriptionDetailDTO> getChinesePrescriptionInfo(@RequestParam("prescriptionId") Long prescriptionId);

    @GetMapping("/updatePayTypeByOrderSn")
    void updatePayTypeByOrderSn(@RequestParam("orderSn") String orderSn, @RequestParam("payType") Integer payType);

    /**
     * 查询订单扩展信息
     *
     * @author liuqiuyi
     * @date 2023/2/12 14:51
     */
    @PostMapping("/query/order/extend")
    Result<OrderExtendResponse> queryOrderExtend(@RequestBody QueryOrderExtendRequest queryOrderExtendRequest);

    /**
     * 通过时间段查询相关处方
     */
    @PostMapping("/query/order/selectOrderDeliveryDTOList")
    Result<List<OrderDeliveryDTO>> selectOrderDeliveryDTOList(
            @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss") @RequestParam("dateFrom") Date dateFrom,
            @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss") @RequestParam("dateTo") Date dateTo);

    /**
     * 查询日期范围内所有没有售后的中药订单信息
     *
     * @param startDate
     * @param endDate
     * @return
     */
    @PostMapping("/getInitMedicationChineseOrderListByDate")
    List<MedicationDealDTO> getInitMedicationChineseOrderListByDate(@RequestParam("startDate") String startDate, @RequestParam("endDate") String endDate);

    /**
     * 查询虚拟父订单表,且B2c订单不为空
     *
     * @author liuqiuyi
     * @date 2024/2/18 13:55
     */
    @GetMapping("/get-combine-orderSn")
    Result<Set<String>> getCombineOrderSnByB2cOrderNotNull(@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") @RequestParam(value = "dateStart", required = false) LocalDateTime dateStart,
                                                           @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") @RequestParam(value = "dateEnd", required = false) LocalDateTime dateEnd,
                                                           @RequestParam(value = "orderStatus", required = false) Integer orderStatus);

    @GetMapping("/getHealthPrescriptionPostSaleStatusInfo")
    Result<Map<Long, Integer>> getHealthPrescriptionPostSaleStatusInfo(@RequestParam("healthPrescriptionIds") List<Long> healthPrescriptionIds);

    @GetMapping("/getOrderItemListByOrderId")
    Result<List<OrderItemDetailVO>> getOrderItemListByOrderId(@RequestParam("orderId") Long orderId);

    @GetMapping("/getOrderItemByOrderItemId")
    Result<OrderItemDetailVO> getOrderItemByOrderItemId(@RequestParam("orderItemId") Long orderItemId);

    @GetMapping("/getOrderTypeByOrderId")
    Result<Integer> getOrderTypeByOrderId(@RequestParam("orderId") Long orderId);

    @GetMapping("/getInitMedicationWesternOrderListByDate")
    Result<List<MedicationDealDTO>> getInitMedicationWesternOrderListByDate(@RequestParam("startDate") String startDate, @RequestParam("endDate") String endDate);

    @GetMapping("/getOrderInfoByPatientIdAndOrderTime")
    Result<List<PatientOrderVO>> getOrderInfoByPatientIdAndOrderTime(@RequestParam("ucPatientIdList") List<Long> ucPatientIdList, @RequestParam("orderType") Integer orderType, @RequestParam("startDate") Date startDate, @RequestParam("endDate") Date endDate);

    @GetMapping("/getNewestOrderTimeByUserId")
    Result<Date> getNewestOrderTimeByUserId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("doctorId") Long doctorId, @RequestParam("orderType") Integer orderType);

    @GetMapping("/getOrderInfoByOrderTime")
    Result<List<PatientOrderVO>> getOrderInfoByOrderTime(@RequestParam("startDate") Date startDate, @RequestParam("endDate") Date endDate);

    /**
     * 根据订单编号获取同层级所有子订单的 item 信息
     * <p/>如果传入的是父订单编号,返回所有子订单的item
     * <p/>如果传入的是子订单编号,则先找父订单,在获取父订单所有子订单的item
     *
     * @author liuqiuyi
     * @date 2024/5/25 16:21
     */
    @GetMapping("/getAllOrderItemBySubOrderSn")
    Result<List<OrderItemDTO>> getAllOrderItemBySubOrderSn(@RequestParam("orderSn") String orderSn);

    @PostMapping("/getAgreementDeliveryInfo")
    Result<List<AgreementDeliveryInfoVO>> getAgreementDeliveryInfo(@RequestBody AgreementOrderReq agreementOrderReq);

    /**
     * 获取协定方发货时间（只获取这个）
     *
     * @param agreementOrderReq
     * @return
     */
    @PostMapping("/getOnlyDeliveryMsg")
    Result<List<AgreementDeliveryInfoVO>> getOnlyDeliveryMsg(@RequestBody AgreementOrderReq agreementOrderReq);

    /**
     * 查询订单结算数据
     *
     * @param request
     * @return
     */
    @PostMapping("/policy/getSettlementData")
    Result<SettlementDataResponse> getSettlementData(@RequestBody SettlementDataRequest request);

    @PostMapping("/getCartItemIdList")
    Result<List<Long>> getCartItemIdList(@RequestBody List<MallPrescriptionReq> mallPrescriptionReqList);

    /**
     * 处理线上药品签收 更新用药周期计划
     *
     * @param orderSnList
     * @return
     */
    @PostMapping("/medicationCyclePlan/onlineSign")
    Result<Void> onlineSignMedicationCyclePlan(@RequestBody List<String> orderSnList);

    /**
     * 根据手机号查询该患者最新的一次购买收货地址
     */
    @PostMapping("/getLastShippingIdByUcPatientIdList")
    Result<Map<Long, Long>> getLastShippingIdByUcPatientIdList(@RequestBody List<Long> ucPatientIdList);

    /**
     * 根据处方编号查询订单政策
     *
     * @param instanceSns
     * @return
     */
    @PostMapping("/listPolicyByInstanceSns")
    Result<List<OmsOrderSkuIncentivePolicyDO>> listPolicyByInstanceSns(@RequestBody Set<String> instanceSns);

    @PostMapping("/getCartItemInfo")
    Result<List<OrderCartItemVO>> getCartItemInfo(@RequestBody List<MallPrescriptionReq> mallPrescriptionReqList);

    @GetMapping("/getNotBuyCartItemInfo")
    Result<List<OrderCartItemVO>> getNotBuyCartItemInfo(@RequestParam(value = "ucUserId", required = false) Long ucUserId);

    /**
     * 关联订单签收MsgId
     */
    @PutMapping("/associatOrderSignMsgId")
    Result<Void> associatOrderSignMsgId(@RequestParam("orderSn") String orderSn, @RequestParam("mgsId") String msgId);

    /**
     * 根据处方编号查询订单创建信息
     *
     * @param instanceSns
     * @return
     */
    @PostMapping("/listOrderPrescriptionByInstanceSns")
    Result<List<OrderPrescriptionInstanceVO>> listOrderPrescriptionByInstanceSns(@RequestBody List<String> instanceSns);


    /**
     * 根据子处方编码查询订单已签收信息
     *
     * @param instanceSns
     * @return
     */
    @PostMapping("/listReceiptedByInstanceSns")
    Result<List<OrderReceiptedVO>> listReceiptedByInstanceSns(@RequestBody List<String> instanceSns);
}

