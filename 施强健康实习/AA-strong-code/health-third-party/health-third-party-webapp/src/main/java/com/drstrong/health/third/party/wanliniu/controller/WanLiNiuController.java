package com.drstrong.health.third.party.wanliniu.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.wanliniu.reponse.WanLiNiuPostSaleInfoVO;
import com.drstrong.health.third.party.model.wanliniu.reponse.WanLiNiuTradeInfoVO;
import com.drstrong.health.third.party.remote.api.wanliniu.WanLiNiuRemoteApi;
import com.drstrong.health.third.party.wanliniu.service.WanLiNiuService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author huangpeng
 * @description WanLiNiuController
 * @since 2025/7/7
 */
@RestController
@RequestMapping("/inner/wanliniu")
@Slf4j
public class WanLiNiuController implements WanLiNiuRemoteApi {

    @Resource
    private WanLiNiuService wanLiNiuService;

    @PostMapping("/batch/query/order")
    @ApiOperation(value = "批量查询订单", httpMethod = "POST")
    public Result<List<WanLiNiuTradeInfoVO>> batchQueryOrder() {
        return Result.success(wanLiNiuService.batchQueryOrder());
    }

    @PostMapping("/batch/query/postSale")
    @ApiOperation(value = "批量查询售后订单", httpMethod = "POST")
    public Result<List<WanLiNiuPostSaleInfoVO>> batchQueryPostSale() {
        return Result.success(wanLiNiuService.batchQueryPostSale());
    }

}
