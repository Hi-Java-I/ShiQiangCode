package com.drstrong.health.datasync.controller.mall.order;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.datasync.model.ehp.entity.ErpDataRepairRequest;
import com.drstrong.health.datasync.model.mall.order.dto.OrderDataCheckRequest;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.service.mall.order.IMallOrderService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

/**
 * 订单相关 controller
 *
 * @author liuqiuyi
 * @date 2022/11/16 09:45
 */
@RestController
@RequestMapping("/inner/mall/order")
public class MallOrderController {
    @Resource
    IMallOrderService mallOrderService;

    @Resource
    IncrementPrimaryKeyService incrementPrimaryKeyService;

    @PostMapping("/data/check")
    public Result<String> dataCheck(@RequestBody OrderDataCheckRequest orderDataCheckRequest) {
//        String msg = mallOrderService.checkOrderInfo(orderDataCheckRequest);
//        return Result.success(msg);
        return Result.success();
    }

    @PostMapping("/data/delete")
    public Result<String> dataDelete(@RequestBody OrderDataCheckRequest orderDataCheckRequest) {
//		mallOrderService.deleteMoveData(orderDataCheckRequest);
        return Result.success();
    }

    /**
     * 执行 redis 自增主键初始化,供应链数据迁移需要
     *
     * @author liuqiuyi
     * @date 2024/1/25 14:46
     */
    @PostMapping("/incr-key/init")
    public Result<Void> incrKeyInit(Integer deleteOldKey) {
//        incrementPrimaryKeyService.incrKeyInit(deleteOldKey);
        return Result.success();
    }

    /**
     * 订单 sku 占用库存校准
     *
     * @author liuqiuyi
     * @date 2024/2/7 15:58
     */
    @PostMapping("/stock/verify")
    public Result<Void> orderStockVerify() {
        mallOrderService.orderStockVerify();
        return Result.success();
    }

    /**
     * 20250613 协定方售后明细异常数据处理
     * https://txnbzwmryle.feishu.cn/wiki/MfgFwIVNli882wkTmoscawz8nXb?docs_banner_login=
     *
     * @author liuqiuyi
     * @date 2025/6/13 10:18
     */
    @PostMapping("/xdf/post_sale_order_item/repair")
    public Result<Void> repairPostSaleOrderItem(@RequestBody Set<String> mallPostSaleSnList) {
//        mallOrderService.repairPostSaleOrderItem(mallPostSaleSnList);
        return Result.success();
    }

    /**
     * 20250630 erp 数据修复
     *
     * @author liuqiuyi
     * @date 2025/6/30 21:32
     */
    @PostMapping("/erp/repair")
    public Result<Void> erpDataRepair(@RequestBody List<ErpDataRepairRequest> erpDataRepairRequestList) {
        mallOrderService.erpDataRepair(erpDataRepairRequestList);
        return Result.success();
    }
}
