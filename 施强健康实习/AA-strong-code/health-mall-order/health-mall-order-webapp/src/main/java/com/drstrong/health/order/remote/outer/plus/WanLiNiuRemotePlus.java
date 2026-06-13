package com.drstrong.health.order.remote.outer.plus;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.deposit.ThirdDepositOrder;
import com.drstrong.health.third.party.model.supplier.zb.enums.ZbEnum;
import com.drstrong.health.third.party.model.wanliniu.reponse.WanLiNiuTradeInfoVO;
import com.drstrong.health.third.party.remote.api.supplier.zb.ZbRemoteApi;
import com.drstrong.health.third.party.remote.api.wanliniu.WanLiNiuRemoteApi;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author huangpeng
 * @description WanLiNiuRemotePlus
 * @since 2025/7/8
 */
@Service
@Slf4j
public class WanLiNiuRemotePlus {

    @Resource
    private WanLiNiuRemoteApi wanLiNiuRemoteApi;

    @Resource
    private ZbRemoteApi zbRemoteApi;

    public List<WanLiNiuTradeInfoVO> batchQueryOrder() {
        try {
            log.info("invoke WanLiNiuRemotePlus.batchQueryOrder");
            Result<List<WanLiNiuTradeInfoVO>> listResult = wanLiNiuRemoteApi.batchQueryOrder();
            if (Objects.isNull(listResult) || !listResult.isSuccess()) {
                log.info("invoke WanLiNiuRemotePlus.batchQueryOrder() result is error! result:{}", listResult);
                return Lists.newArrayList();
            }
            log.info("invoke WanLiNiuRemotePlus.batchQueryOrder,result:{}", listResult);
            return listResult.getData();
        } catch (Exception e) {
            log.error("invoke WanLiNiuRemotePlus.batchQueryOrder() an error occurred!", e);
            throw new BusinessException("查询三方万里牛订单信息异常");
        }
    }

    public Boolean sendThirdOrderRequest(List<ThirdDepositOrder> orderList) {
        try {
            log.info("invoke WanLiNiuRemotePlus.sendThirdOrderRequest,orderList:{}", orderList);
            Result<Void> result = zbRemoteApi.sendThirdOrderRequest(orderList, ZbEnum.GSP.getValue());
            if (Objects.isNull(result) || !result.isSuccess()) {
                log.info("invoke WanLiNiuRemotePlus.sendThirdOrderRequest() result is error! result:{}", result);
                return Boolean.FALSE;
            }
            log.info("成功推送三方万里牛订单到中宝");
            return Boolean.TRUE;
        } catch (Exception e) {
            log.error("invoke WanLiNiuRemotePlus.sendThirdOrderRequest() an error occurred!", e);
            throw new BusinessException("推送三方万里牛订单到中宝异常");
        }
    }
}
