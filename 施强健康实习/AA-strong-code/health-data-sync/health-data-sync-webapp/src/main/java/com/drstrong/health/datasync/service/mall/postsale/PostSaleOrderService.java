package com.drstrong.health.datasync.service.mall.postsale;

import com.drstrong.health.datasync.model.ehp.entity.PostSale;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderDO;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderRecordDO;

import java.util.List;
import java.util.Set;

/**
 * @author huangpeng
 * @description PostSaleOrderService
 * @since 2024/1/18
 */

public interface PostSaleOrderService {

    Long getIncrementValue();

    void saveOrUpdatePostSaleOrder(PostsaleOrderDO postsaleOrder, String postsaleSn, PostsaleOrderRecordDO postsaleOrderRecord);

    void syncPostSaleOrderInfo(Long postSaleId);

    PostsaleOrderDO getByESalesId(Long eSalesId);

    void updateBatchByPostsaleId(List<Long> postsaleOrderIds);

    List<PostsaleOrderDO> getByOrderSnList(Set<String> orderSnList);

    List<PostsaleOrderDO> getByOrderSn(String orderSn);

    List<PostsaleOrderDO> listByPostSaleSns(Set<String> postSaleSns);
}
