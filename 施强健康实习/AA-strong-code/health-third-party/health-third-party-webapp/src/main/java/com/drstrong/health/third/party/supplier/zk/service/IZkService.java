package com.drstrong.health.third.party.supplier.zk.service;


import com.drstrong.health.third.party.model.deposit.PharmacyOrderInfo;
import com.drstrong.health.third.party.model.supplier.zk.dto.ZkGoodsResultDTO;
import com.drstrong.health.third.party.model.supplier.zk.dto.ZkOrderInfoDTO;
import com.drstrong.health.third.party.model.supplier.zk.dto.ZkStockResultDTO;

import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2023/7/12 17:13
 */
public interface IZkService {

    /**
     * 根据三方id，查询库存
     */
    List<ZkStockResultDTO.ZkStockDTO> queryStockByGoodIds(Set<String> goodsIds);

    /**
     * 根据三方id，查询商品详情
     */
    List<ZkGoodsResultDTO.ZkGoodsDetailDTO> queryZkGoods(Set<String> goodsIds);

    /**
     * 推送订单
     */
    Boolean sendOrderRequest(PharmacyOrderInfo pharmacyOrderInfo);

    /**
     * 订单同步
     */
    List<ZkOrderInfoDTO> getOrderList(Integer agencyId, List<String> orderList);

    /**
     * 订单取消
     */
    Boolean cancelOrder(Integer agencyId, String orderSn);
}
