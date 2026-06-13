package com.drstrong.health.third.party.supplier.zb.service;

import com.drstrong.health.third.party.model.deposit.*;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.supplier.zb.dto.response.ZbResult;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/6/12 20:55
 */
public interface IZbService {

    ZbResult<OrderFeedbackBody> sendOrderRequest(DepositOrder order, Integer zbType);

    ZbResult<ZbMedicineInventoryBody> getMedicineInventoryRequest(String storeId, Integer page, Integer zbType);

    ZbResult<ZbMedicineListBody> getMedicineListRequest(List<String> medicineIds, Integer zbType);

    ZbResult<Void> sendMedicineList(List<DepositMedicine> medicine, Integer zbType);

    ZbResult<ZbMedicineListBody> getMedicalDetail(String queryStr, Integer zbType);

    ZbResult<ZbOrderDetailFeedbackBody> cancelOrderDetailRequest(List<ZbCancelOrderDetailVo> detailVo, String orderId, Integer zbType);

    ZbResult<OrderFeedbackBody> getOrderState(String ids, Integer zbType);

    OrderFeedbackSingleResult returnConfirmation(RouteCallbackRequest routeCallbackRequest);

    void logisticsCallBack(ZbLogisticsCallBackVo zbLogisticsCallBackVo);

    ZbResult<ZbOrderDetailFeedbackBody> cancelOrderRequest(String orderId, Integer zbType);

    ZbResult<Void> sendThirdOrderRequest(List<ThirdDepositOrder> orderList, Integer zbType);

    ZbResult<Void> sendThirdPostSaleOrderRequest(List<ThirdPostSaleOrder> postSaleOrderList, Integer zbType);
}
