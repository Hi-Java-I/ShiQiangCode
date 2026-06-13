package com.drstrong.health.third.party.supplier.yt.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.deposit.PharmacyOrderInfo;
import com.drstrong.health.third.party.model.supplier.yt.dto.YtGoodsResultDTO;
import com.drstrong.health.third.party.model.supplier.yt.dto.YtOrderInfoDTO;
import com.drstrong.health.third.party.remote.api.supplier.yt.YtRemoteApi;
import com.drstrong.health.third.party.supplier.yt.service.IYtService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2023/7/13 11:55
 */
@Slf4j
@Api(tags = "英特三方请求入口")
@RestController
@RequestMapping("/inner/yt/request")
public class YtRemoteController implements YtRemoteApi {

    @Resource
    private IYtService ytService;

    @Override
    public Result<List<YtGoodsResultDTO.YtGoodsDetailDTO>> getStockAndPriceList(Set<String> codeList) {
        return Result.success(ytService.getStockAndPriceList(codeList));
    }

    @Override
    public Result<Boolean> sendOrderRequest(PharmacyOrderInfo pharmacyOrderInfo) {
        return Result.success(ytService.sendOrderRequest(pharmacyOrderInfo));
    }

    @Override
    public Result<List<YtOrderInfoDTO>> getOrderList(Integer agencyId, List<String> orderList) {
        return Result.success(ytService.getOrderList(agencyId, orderList));
    }
}
