package com.drstrong.health.third.party.remote.api.wanliniu;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.wanliniu.reponse.WanLiNiuPostSaleInfoVO;
import com.drstrong.health.third.party.model.wanliniu.reponse.WanLiNiuTradeInfoVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

/**
 * @author huangpeng
 * @description WanLiNiuRemoteApi
 * @since 2025/7/7
 */
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/wanliniu")
public interface WanLiNiuRemoteApi {

    @PostMapping("/batch/query/order")
    @ApiOperation(value = "批量查询订单", httpMethod = "POST")
    Result<List<WanLiNiuTradeInfoVO>> batchQueryOrder();

    @PostMapping("/batch/query/postSale")
    @ApiOperation(value = "批量查询售后订单", httpMethod = "POST")
    Result<List<WanLiNiuPostSaleInfoVO>> batchQueryPostSale();
}
