package com.drstrong.health.order.job;

import com.drstrong.health.order.service.ThirdTradeService;
import com.xxl.job.core.biz.model.ReturnT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description WanLiNiuTradeJob
 * @since 2025/7/8
 */
@Slf4j
@RestController
@RequestMapping("/inner/timedTask/order")
public class ThirdTradeJob {

    @Resource
    private ThirdTradeService thirdTradeService;

    /**
     * 同步三方(万里牛)订单信息
     *
     * @return
     */
    @RequestMapping("/syncThirdOrderInfo")
    protected ReturnT<String> syncThirdOrderInfo() {
        log.info("syncThirdOrderInfoJobHandler---start---->同步三方(万里牛)订单信息");
        try {
            thirdTradeService.syncThirdOrderInfo();
        } catch (Exception e) {
            log.error("invoke xxljob syncThirdOrderInfoJobHandler fail !!", e);
        }
        log.info("syncThirdOrderInfoJobHandler---end---->同步三方(万里牛)订单信息");
        return ReturnT.SUCCESS;
    }
}
