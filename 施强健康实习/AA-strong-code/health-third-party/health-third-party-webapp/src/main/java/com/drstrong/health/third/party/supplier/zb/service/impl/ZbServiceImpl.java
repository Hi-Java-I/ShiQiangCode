package com.drstrong.health.third.party.supplier.zb.service.impl;

import cn.hutool.core.text.StrPool;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.remote.api.order.plus.OrderConfigRemotePlus;
import com.drstrong.health.postsale.remote.api.PostsaleManageFacade;
import com.drstrong.health.sleuth.utils.TraceUtil;
import com.drstrong.health.third.party.his.feign.InnerOrderRemoteFeign;
import com.drstrong.health.third.party.model.deposit.*;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.model.route.request.RouteMappingRequest;
import com.drstrong.health.third.party.route.service.IRouteService;
import com.drstrong.health.third.party.supplier.zb.constants.ZbConstant;
import com.drstrong.health.third.party.supplier.zb.dto.request.ZbRequest;
import com.drstrong.health.third.party.supplier.zb.dto.response.ZbResult;
import com.drstrong.health.third.party.supplier.zb.model.bo.LogisticsZbCallBackBO;
import com.drstrong.health.third.party.supplier.zb.properties.ZbProperties;
import com.drstrong.health.third.party.supplier.zb.service.IZbService;
import com.drstrong.health.third.party.supplier.zb.util.ZbRequestUtils;
import com.drstrong.health.ware.model.result.ResultVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/6/12 20:59
 */
@Service
@Slf4j
public class ZbServiceImpl implements IZbService {

    @Resource
    private ZbProperties zbProperties;

    @Resource
    private ZbRequestUtils zbRequestUtils;

    @Autowired
    private PostsaleManageFacade postsaleManageFacade;

    @Autowired
    private IRouteService iRouteService;

    @Resource
    private InnerOrderRemoteFeign innerOrderRemoteFeign;

    @Resource
    private OrderConfigRemotePlus orderConfigRemotePlus;

    @Override
    public ZbResult<OrderFeedbackBody> sendOrderRequest(DepositOrder order, Integer zbType) {
        Ensure.that(order).isNotNull().orThrowBusinessException("order参数不能为空");
        Ensure.that(zbType).isNotNull().orThrowBusinessException("zbType参数不能为空");
        Map<String, Object> params = Maps.newHashMap();
        params.put("store_id", zbProperties.getStoreId());
        params.put("order", order);
        ZbRequest zbRequest = new ZbRequest(zbType, zbProperties.getSendOrderRequestUrl(), ZbConstant.send_order, params);
        return zbRequestUtils.execute(zbRequest, OrderFeedbackBody.class);
    }

    @Override
    public ZbResult<Void> sendThirdOrderRequest(List<ThirdDepositOrder> orderList, Integer zbType) {
        Ensure.that(orderList).isNotEmpty().orThrowBusinessException("orderList参数不能为空");
        Ensure.that(zbType).isNotNull().orThrowBusinessException("zbType参数不能为空");
        Map<String, Object> params = Maps.newHashMap();
        params.put("list", JSON.toJSON(orderList));
        ZbRequest zbRequest = new ZbRequest(zbType, zbProperties.getSendThirdOrderRequestUrl(), ZbConstant.send_third_order, params);
        return zbRequestUtils.execute(zbRequest, Void.class);
    }

    @Override
    public ZbResult<Void> sendThirdPostSaleOrderRequest(List<ThirdPostSaleOrder> postSaleOrderList, Integer zbType){
        Ensure.that(postSaleOrderList).isNotEmpty().orThrowBusinessException("postSaleOrderList参数不能为空");
        Ensure.that(zbType).isNotNull().orThrowBusinessException("zbType参数不能为空");
        Map<String, Object> params = Maps.newHashMap();
        params.put("list", JSON.toJSON(postSaleOrderList));
        ZbRequest zbRequest = new ZbRequest(zbType, zbProperties.getSendThirdOrderRequestUrl(), ZbConstant.send_third_postSale_order, params);
        return zbRequestUtils.execute(zbRequest, Void.class);
    }

    @Override
    public ZbResult<ZbMedicineInventoryBody> getMedicineInventoryRequest(String storeId, Integer page, Integer zbType) {
        Ensure.that(storeId).isNotNullOrEmpty().orThrowBusinessException("storeId参数不能为空");
        Ensure.that(page).isNotNull().orThrowBusinessException("分页参数不能为空");
        Ensure.that(zbType).isNotNull().orThrowBusinessException("zbType参数不能为空");
        Map<String, Object> params = Maps.newHashMap();
        params.put("store_id", storeId);
        params.put("page", page);
        ZbRequest zbRequest = new ZbRequest(zbType, zbProperties.getGetMedicineInventoryRequestUrl(), ZbConstant.sync_inventory, params);
        return zbRequestUtils.execute(zbRequest, ZbMedicineInventoryBody.class);
    }

    @Override
    public ZbResult<ZbMedicineListBody> getMedicineListRequest(List<String> medicineIds, Integer zbType) {
        Ensure.that(medicineIds).isNotEmpty().orThrowBusinessException("药品ID参数不能为空");
        Ensure.that(zbType).isNotNull().orThrowBusinessException("zbType参数不能为空");
        log.info("查询药品库存参数：medicineIds:{}, zbType:{}", medicineIds, zbType);
        Map<String, Object> params = Maps.newHashMap();
        params.put("medicine_ids", String.join(StrPool.COMMA, medicineIds));
        ZbRequest zbRequest = new ZbRequest(zbType, zbProperties.getGetMedicineListRequestUrl(), ZbConstant.sync_inventory, params);
        return zbRequestUtils.execute(zbRequest, ZbMedicineListBody.class);
    }

    @Override
    public ZbResult<Void> sendMedicineList(List<DepositMedicine> medicine, Integer zbType) {
        log.info("同步药品信息：medicine:{}, zbType:{}", medicine, zbType);
        Ensure.that(medicine).isNotEmpty().orThrowBusinessException("medicine参数不能为空");
        Ensure.that(zbType).isNotNull().orThrowBusinessException("zbType参数不能为空");
        Map<String, Object> params = Maps.newHashMap();
        params.put("medicine", medicine);
        ZbRequest zbRequest = new ZbRequest(zbType, zbProperties.getSendMedicineListRequestUrl(), ZbConstant.sync_medicine, params);
        return zbRequestUtils.execute(zbRequest, Void.class);
    }

    @Override
    public ZbResult<ZbMedicineListBody> getMedicalDetail(String queryStr, Integer zbType) {
        Ensure.that(queryStr).isNotNullOrEmpty().orThrowBusinessException("medicine参数不能为空");
        Ensure.that(zbType).isNotNull().orThrowBusinessException("zbType参数不能为空");
        Map<String, Object> params = Maps.newHashMap();
        params.put("qrystr", queryStr);
        ZbRequest zbRequest = new ZbRequest(zbType, zbProperties.getGetMedicineDetailRequestUrl(), ZbConstant.get_order_detail, params);
        return zbRequestUtils.execute(zbRequest, ZbMedicineListBody.class);
    }

    @Override
    public ZbResult<ZbOrderDetailFeedbackBody> cancelOrderRequest(String orderId, Integer zbType) {
        Ensure.that(orderId).isNotNullOrEmpty().orThrowBusinessException("订单号不能为空");
        //灰度发布，记录环境信息
        RouteMappingRequest request = new RouteMappingRequest();
        request.setBusinessId(orderId);
        request.setCallbackType(RouteConstant.CALLBACK_TYPE_CANCEL_ORDER);
        request.setEnv(TraceUtil.getCurrentEnv());
        request.setTargetEnv(TraceUtil.getTargetEnv());
        iRouteService.recordMapping(request);
        Map<String, Object> params = Maps.newHashMap();
        params.put("order_id", orderId);
        ZbRequest zbRequest = new ZbRequest(zbType, zbProperties.getCancelOrderRequestUrl(), ZbConstant.cancel_order, params);
        return zbRequestUtils.execute(zbRequest, ZbOrderDetailFeedbackBody.class);
    }

    @Override
    public ZbResult<ZbOrderDetailFeedbackBody> cancelOrderDetailRequest(List<ZbCancelOrderDetailVo> detailVo, String orderId, Integer zbType) {
        Ensure.that(detailVo).isNotEmpty().orThrowBusinessException("订单明细参数不能为空");
        Ensure.that(orderId).isNotNullOrEmpty().orThrowBusinessException("订单号不能为空");
        //灰度发布，记录环境信息
        RouteMappingRequest request = new RouteMappingRequest();
        request.setBusinessId(orderId);
        request.setCallbackType(RouteConstant.CALLBACK_TYPE_CANCEL_ORDER_DETAIL);
        request.setEnv(TraceUtil.getCurrentEnv());
        request.setTargetEnv(TraceUtil.getTargetEnv());
        iRouteService.recordMapping(request);
        Map<String, Object> params = Maps.newHashMap();
        params.put("order_id", orderId);
        params.put("orderdetail", detailVo);
        ZbRequest zbRequest = new ZbRequest(zbType, zbProperties.getCancelOrderDetailRequestUrl(), ZbConstant.cancel_order_detail, params);
        return zbRequestUtils.execute(zbRequest, ZbOrderDetailFeedbackBody.class);
    }

    @Override
    public ZbResult<OrderFeedbackBody> getOrderState(String ids, Integer zbType) {
        Ensure.that(ids).isNotNullOrEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(zbType).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Map<String, Object> params = Maps.newHashMap();
        params.put("ids", ids);
        ZbRequest zbRequest = new ZbRequest(zbType, zbProperties.getGetOrderStateRequestUrl(), ZbConstant.sync_order_status, params);
        return zbRequestUtils.execute(zbRequest, OrderFeedbackBody.class);
    }

    @Override
    public OrderFeedbackSingleResult returnConfirmation(RouteCallbackRequest routeCallbackRequest) {
        ZbReturnConfirmation<List<ZbFeedBackDetailVo>> confirmationInfo = new ObjectMapper().convertValue(routeCallbackRequest.getRequest(), ZbReturnConfirmation.class);
        OrderFeedbackSingleResult result = postsaleManageFacade.returnConfirmation(confirmationInfo);
        return result;
    }

    /**
     * 从原先的调b2c的服务改成直接调order服务
     * @param zbLogisticsCallBackVo
     */
    @Override
    public void logisticsCallBack(ZbLogisticsCallBackVo zbLogisticsCallBackVo) {
        log.info("GSP回调更新物流信息参数 -> {}", JsonUtils.toJSONString(zbLogisticsCallBackVo));
        String orderSn = zbLogisticsCallBackVo.getId();
        Boolean flag = OrderTypeEnum.checkB2cOrder(orderSn);
        if (flag && !orderConfigRemotePlus.checkUseNewBusiness()) {
            log.info("当前订单为老供应链订单，但由于目前都是新供应链订单，因此不做处理，订单编号为：{}", orderSn);
        } else {
            LogisticsZbCallBackBO logisticsZbCallBackBO = LogisticsZbCallBackBO.builder()
                    .id(zbLogisticsCallBackVo.getId())
                    .status(zbLogisticsCallBackVo.getStatus())
                    .returned(zbLogisticsCallBackVo.getReturned())
                    .oldDeliveryId(zbLogisticsCallBackVo.getOldDeliveryId())
                    .oldCompanyCode(zbLogisticsCallBackVo.getOldCompanyCode())
                    .deliveryId(zbLogisticsCallBackVo.getDeliveryId())
                    .companyCode(zbLogisticsCallBackVo.getCompanyCode()).build();
            ResultVO<Void> resultVO = innerOrderRemoteFeign.callBack(logisticsZbCallBackBO);
            log.info("GSP调用商城更新物流信息完成，订单编号为：{},结果为：{}", orderSn, JSONUtil.toJsonStr(resultVO));
        }
    }
}
