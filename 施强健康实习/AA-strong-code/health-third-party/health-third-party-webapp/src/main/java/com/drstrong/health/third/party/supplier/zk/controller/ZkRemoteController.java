package com.drstrong.health.third.party.supplier.zk.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.deposit.PharmacyOrderInfo;
import com.drstrong.health.third.party.model.supplier.zk.dto.ZkGoodsResultDTO;
import com.drstrong.health.third.party.model.supplier.zk.dto.ZkOrderInfoDTO;
import com.drstrong.health.third.party.model.supplier.zk.dto.ZkStockResultDTO;
import com.drstrong.health.third.party.remote.api.supplier.zk.ZkRemoteApi;
import com.drstrong.health.third.party.supplier.zk.service.IZkService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2023/7/12 19:50
 */
@Slf4j
@Api(tags = "振康三方请求入口")
@RestController
@RequestMapping("/inner/zk/request")
public class ZkRemoteController implements ZkRemoteApi {

    @Resource
    private IZkService zkService;

    @Override
    public Result<List<ZkStockResultDTO.ZkStockDTO>> queryStockByGoodIds(Set<String> goodsIds) {
        return Result.success(zkService.queryStockByGoodIds(goodsIds));
    }

    @Override
    public Result<List<ZkGoodsResultDTO.ZkGoodsDetailDTO>> queryZkGoods(Set<String> goodsIds) {
        return Result.success(zkService.queryZkGoods(goodsIds));
    }

    @Override
    public Result<Boolean> sendOrderRequest(PharmacyOrderInfo pharmacyOrderInfo) {
        return Result.success(zkService.sendOrderRequest(pharmacyOrderInfo));
    }

    @Override
    public Result<List<ZkOrderInfoDTO>> getOrderList(Integer agencyId, List<String> orderList) {
        return Result.success(zkService.getOrderList(agencyId, orderList));
    }
    @Override
    public Result<Boolean> cancelOrder(Integer agencyId, String orderSn){
        return Result.success(zkService.cancelOrder(agencyId, orderSn));
    }
}
