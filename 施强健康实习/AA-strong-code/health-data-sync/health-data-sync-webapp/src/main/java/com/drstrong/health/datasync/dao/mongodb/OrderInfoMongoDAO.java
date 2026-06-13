package com.drstrong.health.datasync.dao.mongodb;

import com.drstrong.health.order.model.entity.OrderInfoMongoDO;
import com.drstrong.health.datasync.model.mall.order.entity.*;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderDO;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderItemDO;

import java.util.List;
import java.util.Set;

/**
 * @author huangpeng
 * @description OrderInfoMongoDAO
 * @since 2024/2/4
 */

public interface OrderInfoMongoDAO {

    void saveOrUpdateOrderMongo(OrderInfoMongoDO orderInfoMongoDO);

    void saveOrUpdateOrderMongoDO(OmsOrderDO omsOrderDO);

    void saveOrUpdateOrderItemMongoDO(OmsOrderItemDO omsOrderItemDO, String businessSn, Integer businessType);

    void saveOrUpdateOrderReceiverMongoDO(OrderReceiverDO orderReceiverDO);

    void saveOrUpdateOrderInvoiceMongoDO(OmsOrderInvoiceDO orderInvoiceDO);

    void saveOrUpdateLogisticsOrderMongoDO(LogisticsOrderDO logisticsOrderDO);

    void saveOrUpdatePostsaleMongoDO(PostsaleOrderDO postsaleOrderDO);

    void saveOrUpdatePostsaleItemMongoDO(PostsaleOrderItemDO postsaleOrderItemDO);

    void batchSave(List<OrderInfoMongoDO> orderInfoMongoDOList);

    void save(OrderInfoMongoDO orderInfoMongoDO);

    OrderInfoMongoDO findByOrderSn(String orderSn);

    OrderInfoMongoDO findByOrderSnIsNullThrowError(String orderSn);

    List<OrderInfoMongoDO> findByOrderSnList(Set<String> orderSnList);
}
