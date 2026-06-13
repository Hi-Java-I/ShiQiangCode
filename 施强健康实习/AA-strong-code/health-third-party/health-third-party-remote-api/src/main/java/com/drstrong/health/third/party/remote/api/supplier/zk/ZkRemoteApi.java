package com.drstrong.health.third.party.remote.api.supplier.zk;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.deposit.PharmacyOrderInfo;
import com.drstrong.health.third.party.model.supplier.zk.dto.ZkGoodsResultDTO;
import com.drstrong.health.third.party.model.supplier.zk.dto.ZkOrderInfoDTO;
import com.drstrong.health.third.party.model.supplier.zk.dto.ZkStockResultDTO;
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
 * @date 2023/7/12 19:52
 */
@Api(tags = "振康三方调用API")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/zk/request")
public interface ZkRemoteApi {

    @ApiOperation("查询库存")
    @PostMapping("/query/stock-by-goodId")
    Result<List<ZkStockResultDTO.ZkStockDTO>> queryStockByGoodIds(@RequestBody Set<String> goodsIds);

    @ApiOperation("查询振康商品详情")
    @PostMapping("/query/goods/detail")
    Result<List<ZkGoodsResultDTO.ZkGoodsDetailDTO>> queryZkGoods(@RequestBody Set<String> goodsIds);

    @ApiOperation("处方订单同步")
    @PostMapping({"/sendOrderRequest"})
    Result<Boolean> sendOrderRequest(@RequestBody PharmacyOrderInfo pharmacyOrderInfo);

    @ApiOperation("同步订单信息")
    @PostMapping({"/getOrderList"})
    Result<List<ZkOrderInfoDTO>> getOrderList(@RequestParam("agencyId") Integer agencyId, @RequestParam("orderList") List<String> orderList);

    @ApiOperation("订单取消")
    @PostMapping({"/cancelOrder"})
    Result<Boolean> cancelOrder(@RequestParam("agencyId") Integer agencyId, @RequestParam("orderSn") String orderSn);
}
