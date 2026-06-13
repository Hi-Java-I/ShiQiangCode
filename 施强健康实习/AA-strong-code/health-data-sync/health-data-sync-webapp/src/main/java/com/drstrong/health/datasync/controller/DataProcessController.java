package com.drstrong.health.datasync.controller;

import com.drstrong.health.datasync.service.mall.order.OrderDataProcessService;
import com.drstrong.health.product.model.response.result.ResultVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author huangpeng
 * @description DataRollbackController
 * @since 2024/1/19
 */
@RestController
@RequestMapping("/supplyChain/data")
public class DataProcessController {

    @Resource
    private OrderDataProcessService orderDataProcessService;

    /**
     * 同步订单相关数据到mongo中
     * <p/> 用于订单mysql数据同步到mongo，手动处理一致性问题的后门接口
     * <p/> 长期接口,暂时不用删除
     *
     * @param orderSnList
     */
    @PostMapping("/sync/mongo")
    public ResultVO<Void> syncOrderInfoMongoDO(@RequestBody List<String> orderSnList) {
        orderDataProcessService.syncOrderInfoMongoDO(orderSnList);
        return ResultVO.success();
    }
}
