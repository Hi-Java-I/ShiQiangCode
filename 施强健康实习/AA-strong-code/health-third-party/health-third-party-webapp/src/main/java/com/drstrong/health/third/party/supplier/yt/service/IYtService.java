package com.drstrong.health.third.party.supplier.yt.service;

import com.drstrong.health.third.party.model.deposit.PharmacyOrderInfo;
import com.drstrong.health.third.party.model.supplier.yt.dto.YtGoodsResultDTO;
import com.drstrong.health.third.party.model.supplier.yt.dto.YtOrderInfoDTO;

import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2023/7/13 11:13
 */
public interface IYtService {

    /**
     * 获取英特的库存和价格
     */
    List<YtGoodsResultDTO.YtGoodsDetailDTO> getStockAndPriceList(Set<String> codeList);

    /**
     * 推送订单
     */
    Boolean sendOrderRequest(PharmacyOrderInfo pharmacyOrderInfo);

    /**
     *订单同步
     */
    List<YtOrderInfoDTO>  getOrderList(Integer agencyId, List<String> orderList);
}
