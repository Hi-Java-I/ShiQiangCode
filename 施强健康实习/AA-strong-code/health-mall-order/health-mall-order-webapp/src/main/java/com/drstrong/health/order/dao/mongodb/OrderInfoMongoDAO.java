package com.drstrong.health.order.dao.mongodb;


import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderInfoMongoDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.model.request.*;
import com.drstrong.health.order.model.vo.*;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;
import java.util.Set;

/**
 * @author huangpeng
 * @description OrderInfoMongoDAO
 * @since 2024/2/4
 */

public interface OrderInfoMongoDAO {

    Pair<List<OrderAgreementDetailVO>, Long> queryOrderAgreement(OrderAgreementDetailRequest orderAgreementDetailRequest, List<String> prescriptionSnList, Boolean isPage);

    Pair<List<OrderDrugPurchaseDetailVO>, Long> queryOrderDrugPurchaseDetail(OrderDrugPurchaseDetailRequest orderDrugPurchaseDetailRequest, Boolean isPage);

    List<OrderInfoMongoDO> queryOrderDrugPostsaleDetail(OrderDrugPostsaleDetailRequest orderDrugPostsaleDetailRequest);

    Pair<List<OrderFreightIncomeDetailVO>, Long> queryOrderFreightIncomeDetail(OrderFreightIncomeDetailRequest orderFreightIncomeDetailRequest, Boolean isPage);

    Pair<List<OrderFreightPostsaleDetailVO>, Long> queryOrderFreightPostsaleDetail(OrderFreightPostsaleDetailRequest orderFreightPostsaleDetailRequest, Boolean isPage);

    Pair<List<OrderBaseInfoVO>, Long> queryOrderInfo(CmsOrderRequest cmsOrderRequest, Boolean isPage);

    void updateOrderMongoDO(OrderDO orderDO);

    void updateOrderItemMongoDO(List<OrderItemDO> orderItemDOList);

    void updateOrderReceiverMongoDO(OrderInfoMongoDO.OrderReceiverMongoDO orderReceiverMongoDO);

    void updateOrderInvoiceMongoDO(OrderInfoMongoDO.OrderInvoiceMongoDO orderInvoiceMongoDO);

    void updateLogisticsOrderMongoDO(OrderInfoMongoDO.LogisticsOrderMongoDO logisticsOrderDO);

    void batchSave(List<OrderInfoMongoDO> orderInfoMongoDOList);

    void save(OrderInfoMongoDO orderInfoMongoDO);

    OrderInfoMongoDO findByOrderSn(String orderSn);

    OrderInfoMongoDO findByParentOrderSn(String parentOrderSn);

    List<OrderInfoMongoDO> findByOrderSnList(Set<String> orderSnList);

    void updatePostsaleMongoDO(List<OrderInfoMongoDO.PostsaleMongoDO> postsaleMongoDOList, String orderSn);

    void updatePostsaleItemMongoDO(List<OrderInfoMongoDO.PostsaleItemMongoDO> postsaleItemMongoDOList, String orderSn);

    void updateOrderSkuPolicyDO(List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOList);

}
