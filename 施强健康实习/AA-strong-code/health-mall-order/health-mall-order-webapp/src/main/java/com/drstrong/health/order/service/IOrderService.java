package com.drstrong.health.order.service;

import cn.strong.common.base.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.prescription.MedicationDealDTO;
import com.drstrong.health.common.request.SettlementDataRequest;
import com.drstrong.health.common.request.prescription.MallPrescriptionReq;
import com.drstrong.health.common.response.SettlementDataResponse;
import com.drstrong.health.order.dao.mysql.query.OrderQuery;
import com.drstrong.health.order.model.dto.*;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.request.AgreementOrderReq;
import com.drstrong.health.order.model.request.CompensationPolicyRequest;
import com.drstrong.health.order.model.request.DetectAndVerifyDataRequest;
import com.drstrong.health.order.model.request.OrderInfoByRecomIdReq;
import com.drstrong.health.order.model.response.order.AgreementDeliveryInfoVO;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.payment.model.response.his.PaymentHisPayDetailResponse;
import com.drstrong.health.payment.mq.model.PayNotifyBusinessMsg;
import com.drstrong.health.postsale.mq.model.DealPostSaleItemPolicyMqEvent;
import com.drstrong.health.postsale.mq.model.RefundNotifyOrderMqEvent;
import com.drstrong.health.ware.model.deposit.OrderPrescriptionVo;
import com.drstrong.health.ware.model.deposit.OrderStatusVo;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 订单主表服务接口
 */
public interface IOrderService extends IService<OrderDO> {

    /**
     * 支付回调逻辑处理 处理父订单
     */
    void payCallBack(PayNotifyBusinessMsg message);

    /**
     * 客服手动取消 子订单
     */
    void cmsCancelOrder(String orderSn, Integer operateType, Long userId);

    /**
     * 自动审核 父订单
     * <p/>自动审核场景，目前都是父订单
     */
    void autoCheck(String orderSn, Long userId);

    void autoCheckSubOrder(String orderSn, Long userId);

    /**
     * 自动取消 父订单
     */
    void autoCancel(String orderSn, Long userId);

    /**
     * 推送3方商店成功的状态修改 子订单
     */
    void pushThirdStoreSuccess(String orderSn, Long userId);

    /**
     * 推送3方商店失败的状态修改 子订单
     */
    void pushThirdStoreFail(String orderSn, Long userId);

    /**
     * 用户取消订单：待支付->取消订单 父订单
     */
    void customerCancel(String orderSn, Long userId);

    /**
     * 修改状态为推送中 父订单
     */
    void pushing(String orderSn, Long userId);

    /**
     * 根据订单编号查找订单
     */
    OrderDO findByOrderSn(String orderSn);

    /**
     * 根据订单编号查找相关订单
     */
    List<OrderDO> findRelationOrderByOrderSn(String orderSn);

    /**
     * 根据订单 id 查询订单信息,一些老业务上需要
     * <p> 新业务建议使用 orderSn 查询 </>
     */
    OrderDO findByOrderId(Long orderId);

    List<OrderDO> findByOrderIds(List<Long> orderIds);

    /**
     * 根据订单编号集合查询订单信息
     */
    List<OrderDO> findByOrderSnList(Collection<String> orderSnList);

    /**
     * 根据订单编号修改订单状态
     */
    boolean updateOrderStatusByOrderSn(OrderStatusDTO orderStatusDTO);

    /**
     * 根据父订单的orderSn查找所有的子订单信息
     */
    List<OrderDO> findSubOrdersByParentOrderSn(String parentOrderSn);

    /**
     * 根据父订单id批量查找子订单列表
     */
    List<OrderDO> findSubOrdersByParentOrderSns(List<String> parentOrderSns);

    List<OrderDO> findMyParentOrderByPage(OrderQuery orderQuery, Page<?> page);

    /**
     * 按照创建日期从新到旧排序，根据分页条件查询子订单
     */
    List<OrderDO> findSubOrderByPage(Integer orderStatus, Long userId, Page<MyOrderVO> page);

    List<OrderDO> findSubOrderByPage(OrderQuery orderQuery, com.baomidou.mybatisplus.extension.plugins.pagination.Page<?> page);

    /**
     * 查询指定子订单状态的订单列表
     */
    List<OrderDO> getOrderListByOrderSubStatus(Integer orderSubStatus, LocalDateTime createAtStart);

    void refundCallBack(RefundNotifyOrderMqEvent endPostsaleNotifyMqEvent);

    /**
     * 订单全部退货
     */
    void refundGoodsCallBack(String orderSn, Integer operateType, Long userId, Integer returnedStatus, Boolean allReturnedFlag);

    /**
     * 获取父订单编号
     */
    String getParentOrderSn(String orderSn, OrderDO orderDO);

    /**
     * 获取待发货订单数量
     */
    int getWaitDeliverNumber(Long userId);

    /**
     * 订单发货 子订单
     */
    void deliveryOrder(String orderSn, Long userId);

    /**
     * 三方取消订单
     */
    void pharmacyCancel(String orderSn, Long userId);

    /**
     * 订单签收 子订单
     */
    void receivedOrder(String orderSn, Long userId);

    /**
     * 根据父订单编号查询订单类型为包含健康辅助方的订单列表
     */
    List<OrderDO> findContainHealthOrders(Set<String> orderParentSns);

    /**
     * 患者删除订单
     *
     * @param orderSn
     */
    void removeOrder(String orderSn);

    /**
     * 药店已接收状态修改 子订单
     */
    void pushPharmacyReceivedSuccess(String orderSn, Long userId);

    /**
     * 药店已发货状态修改 子订单
     */
    void pharmacyShippedSuccess(String orderSn, Long userId);

    /**
     * 药店发货
     */
    void pharmacyShipped(String orderSn, String deliveryId, Long companyId);

    /**
     * 提供售后模块订单数据
     */
    OrderDTO findOrderDTOByOrderSn(String orderSn, boolean isDealAgreement, boolean ignoreOrderCombineError);

    /**
     * 获取发起售后页面订单数据
     */
    OrderDTO findOrderDTODetailByOrderSn(String orderSn);

    /**
     * 根据店铺id查询符合要求的订单  订单状态为25、27 供应商id为1或者状态为退货
     */
    List<OrderDO> selectByStoreId(Long storeId);

    /**
     * 老方法优化，增加时间范围，避免全表扫描
     *
     * @author liuqiuyi
     * @date 2024/8/24 10:44
     */
    List<OrderStatusVo> getOrderStatusInfo(List<Integer> orderStatusList, List<Integer> orderType, LocalDateTime createAtStart);

    List<OrderPrescriptionVo> getPrescriptionInfo(List<String> orderParentSns, Integer businessType, Long supplierId);

    List<OrderPrescriptionVo> getPrescriptionInfo(OrderDO orderDO);

    /**
     * 根据处方id及处方类型查询订单信息
     */
    List<OrderInfoDTO> getOrderByPrescriptionId(Long businessId, Integer businessType);

    /**
     * 根据处方id获取处方订单快照详情
     */
    List<OrderChinesePrescriptionDetailDTO> getChinesePrescriptionInfo(Long prescriptionId);

    List<OrderInfoDTO> getChineseOrderInfos(List<Long> businessIds, Integer businessType);

    List<RecomMaxEndTimeVO> getDueAtUcPatientIdListByDoctorId(Long doctorId);

    List<RecomMaxEndTimeVO> batchGetDueAtUcPatientIdListByDoctorIds(Set<Long> doctorIds);

    List<ChineseMedicineDeliveryErrorVO> updateNewChineseOrderDelivery(List<ChineseMedicineDeliveryVO> chineseMedicineDeliveryVOS, Integer supplier);

    List<RecomMaxPayTimeVO> batchGetRecomOrderMaxPayTime(Set<Long> doctorIds, String beginDate, String endDate);

    void updateOrderReviewByOrderSn(String orderSn, String reviewContent);

    void updatePayTypeByOrderSn(String orderSn, Integer payType);

    List<PaymentHisPayDetailResponse> getPaymentHisPayDetail(String orderSn);

    List<MedicationDealDTO> getInitMedicationChineseOrderListByDate(String startDate, String endDate);

    List<OrderDeliveryDTO> selectOrderDeliveryDTOList(Date dateFrom, Date dateTo);

    void updateOrderStatusBySn(String orderSn, Integer orderStatus, Integer orderSubStatus, PayNotifyBusinessMsg payMessage);

    List<OrderDO> queryOrderByStatuesAndTypeAndSupplierId(List<Integer> orderStatus, List<Integer> orderTypes, Long supplierId, LocalDateTime createAtStart);

    List<OrderDO> queryDepositOrderInfoByStatues(Set<Integer> orderStatus, Set<Integer> orderTypes, LocalDateTime createAtStart);

    void updateParentOrderStatus(String orderParentSn, Integer afterStatus);

    List<OrderStatusVO> getOrderInfoByRecomId(Set<Long> recomIds, Integer bussinessType);

    Map<Long, Integer> getHealthPrescriptionPostSaleStatusInfo(List<Long> healthPrescriptionIds);

    List<OrderItemDetailVO> getOrderItemListByOrderId(Long orderId);

    OrderItemDetailVO getOrderItemByOrderItemId(Long orderItemId);

    Integer getOrderTypeByOrderItemId(Long orderId);

    List<MedicationDealDTO> getInitMedicationWesternOrderListByDate(String startDate, String endDate);

    List<PatientOrderVO> getOrderInfoByPatientIdAndOrderTime(List<Long> ucPatientIdList, Integer orderType, Date startDate, Date endDate);

    Date getNewestOrderTimeByUserId(Long patientId, Long doctorId, Integer orderType);

    List<PatientOrderVO> getOrderInfoByOrderTime(Date startDate, Date endDate);

    OrderDO getByOrderSn(String orderSn);

    OrderDO findLastOrderByUserId(Long userId);

    /**
     * 根据订单编号获取同层级所有子订单的 item 信息
     * <p/>如果传入的是父订单编号,返回所有子订单的item
     * <p/>如果传入的是子订单编号,则先找父订单,在获取父订单所有子订单的item
     *
     * @author liuqiuyi
     * @date 2024/5/25 16:21
     */
    List<OrderItemDTO> getAllOrderItemBySubOrderSn(String orderSn);

    List<AgreementDeliveryInfoVO> getAgreementDeliveryInfo(AgreementOrderReq agreementOrderReq);

    List<AgreementDeliveryInfoVO> getOnlyDeliveryMsg(AgreementOrderReq agreementOrderReq);

    void dealPostSaleItemPolicy(DealPostSaleItemPolicyMqEvent event);

    List<OrderStatusVO> listOrderInfoByRecomSn(Set<String> recomSnList);

    void compensationPolicyByRequest(CompensationPolicyRequest request);

    void compensationPolicyOrderRelation(CompensationPolicyRequest request);

    SettlementDataResponse getSettlementData(SettlementDataRequest request);

    void detectAndVerifyData(DetectAndVerifyDataRequest request);

    List<OrderStatusVO> getOrderInfoByRecomIdAndBussType(List<String> recomSns, List<Integer> bussinessTypeList);

    List<OrderDO> queryOrderByQuery(OrderQueryVO orderQueryVO);

    List<Long> getCartItemIdList(List<MallPrescriptionReq> mallPrescriptionReqList);

    List<OrderStatusVO> getOrderInfoByRecomIdList(OrderInfoByRecomIdReq orderInfoByRecomIdReq);

    List<OrderDO> orderStatusExceptionCheck(List<Integer> orderSubStatusList);
    Map<Long, String> findLastOrderByUserIdList(List<Long> ucPatientIdList);

    List<OrderInfoDTO> getOrderByInstanceSnList(Set<String> instanceSnList);

    List<OrderCartItemVO> getCartItemInfo(List<MallPrescriptionReq> mallPrescriptionReqList);

    List<OrderCartItemVO> getNotBuyCartItemInfo(Long ucUserId);
    /**
     * 订单关联签名IM消息id
     */
    void associatOrderSignMsgId(String orderSn, String msgId);
    
    /**
     * 根据医生ID和患者ID查询关联订单
     * 
     * @param doctorId 医生ID
     * @param ucPatientId 患者ID
     * @return 订单列表
     */
    OrderDO findOrdersByDoctorIdAndPatientId(Long doctorId, Long ucPatientId);
}