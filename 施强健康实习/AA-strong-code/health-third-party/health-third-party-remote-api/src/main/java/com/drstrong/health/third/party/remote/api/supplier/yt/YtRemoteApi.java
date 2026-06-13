package com.drstrong.health.third.party.remote.api.supplier.yt;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.deposit.PharmacyOrderInfo;
import com.drstrong.health.third.party.model.supplier.yt.dto.YtGoodsResultDTO;
import com.drstrong.health.third.party.model.supplier.yt.dto.YtOrderInfoDTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2023/7/13 11:52
 */
@Api(tags = "英特三方调用API")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/yt/request")
public interface YtRemoteApi {
    /**
     * 查询库存
     *
     * @author liuqiuyi
     * @date 2023/7/13 11:53
     */
    @ApiOperation("查询库存")
    @PostMapping("/query/stock-by-code")
    Result<List<YtGoodsResultDTO.YtGoodsDetailDTO>> getStockAndPriceList(@RequestBody Set<String> codeList);

    /**
     * 推送订单信息
     *
     * @param pharmacyOrderInfo
     * @return
     */
    @ApiOperation("处方订单同步")
    @PostMapping("/sendOrderRequest")
    Result<Boolean> sendOrderRequest(@RequestBody PharmacyOrderInfo pharmacyOrderInfo);

    /**
     * 同步订单信息
     */
    @ApiOperation("同步订单信息")
    @PostMapping("/getOrderList")
    Result<List<YtOrderInfoDTO>> getOrderList(@RequestParam("agencyId") Integer agencyId, @RequestParam("orderList") List<String> orderList);
}
