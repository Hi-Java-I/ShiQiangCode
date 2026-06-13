package com.drstrong.health.third.party.wanliniu.service;

import com.drstrong.health.third.party.model.deposit.OrderFeedbackSingleResult;
import com.drstrong.health.third.party.model.deposit.ZbClosePostSaleOrderReq;
import com.drstrong.health.third.party.model.wanliniu.reponse.WanLiNiuPostSaleInfoVO;
import com.drstrong.health.third.party.model.wanliniu.reponse.WanLiNiuTradeInfoVO;

import java.util.List;

/**
 * @author huangpeng
 * @description WanLiNiuServuce
 * @since 2025/7/7
 */

public interface WanLiNiuService {

    List<WanLiNiuTradeInfoVO> batchQueryOrder();

    List<WanLiNiuPostSaleInfoVO> batchQueryPostSale();

    OrderFeedbackSingleResult closeThirdPostSale(ZbClosePostSaleOrderReq closePostSaleOrderReq);
}
