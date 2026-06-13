package com.drstrong.health.order.controller.cms;

import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.order.model.bo.LogisticsZbCallBackBO;
import com.drstrong.health.order.model.vo.ChineseMedicineDeliveryErrorVO;
import com.drstrong.health.order.model.vo.ChineseMedicineDeliveryVO;
import com.drstrong.health.order.model.vo.LogisticOperateLogResponse;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.order.service.LogisticCompanyService;
import com.drstrong.health.ware.model.result.ResultVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@Slf4j
@Validated
@RestController
@RequestMapping("inner/cms/orders")
public class InnerOrderController {

    @Autowired
    private IOrderService orderService;

    @Resource
    private LogisticCompanyService logisticCompanyService;

    /**
     * 根据导入新中药物流文件更新中药处方物流信息
     */
    @PostMapping("updateNewChineseOrderDelivery")
    public ResultVO<List<ChineseMedicineDeliveryErrorVO>> updateNewChineseOrderDelivery(@Valid @RequestBody List<ChineseMedicineDeliveryVO> chineseMedicineDeliveryVOS, @RequestParam("supplier") Integer supplier) {
        List<ChineseMedicineDeliveryErrorVO> chineseMedicineDeliveryErrorVOS = orderService.updateNewChineseOrderDelivery(chineseMedicineDeliveryVOS, supplier);
        if (CollectionUtils.isNotEmpty(chineseMedicineDeliveryErrorVOS)) {
            log.error("updateChineseOrderDelivery chineseMedicineDeliveryErrorVOS={}", chineseMedicineDeliveryErrorVOS);
        }
        return ResultVO.success(chineseMedicineDeliveryErrorVOS);
    }

    /**
     * 手动更新物流信息
     * 兼容：中药 + 西药
     */
    @ApiOperation(value = "手动更新物流信息")
    @GetMapping("updateLogistics")
    public ResultVO<Void> updateLogistics(@RequestParam("orderSn") String orderSn, @RequestParam("userId") Long userId, @RequestParam("userName") String userName) {
        log.info("新商城手动更新该订单物流信息参数 ->{}", orderSn);
        try {
            return logisticCompanyService.updateLogistics(orderSn, userId, userName);
        } catch (Exception e) {
            return ResultVO.failed(e.getMessage());
        }
    }

    /**
     * 中宝回调更新物流信息(不包含GSP)
     * B2C入口:
     *      /zb/logistics/change/company
     * 兼容：中药 + 西药
     */
    @ApiOperation(value = "中宝回调更新物流信息")
    @PostMapping("/logistcsCallBack")
    public ResultVO<Void> callBack(@RequestBody LogisticsZbCallBackBO logisticsZbCallBackBO) {
        log.info("中宝回调更新订单物流信息参数 -> {}", JsonUtils.toJSONString(logisticsZbCallBackBO));
        logisticCompanyService.callBack(logisticsZbCallBackBO);
        return ResultVO.success();
    }

    /**
     * GSP回调更新物流信息
     * third-party入口：
     *    /zb/request/gsp/logistics/change/company
     * 由于GSP更新物流信息回调没有老物流信息，因此拆离GSP和中宝，单独进行处理
     */
    @ApiOperation(value = "GSP回调更新物流信息")
    @PostMapping("/gsp/logistcsCallBack")
    public ResultVO<Void> gspCallBack(@RequestBody LogisticsZbCallBackBO logisticsZbCallBackBO) {
        log.info("GSP回调更新订单物流信息参数 -> {}", JsonUtils.toJSONString(logisticsZbCallBackBO));
        logisticCompanyService.gspCallBack(logisticsZbCallBackBO);
        return ResultVO.success();
    }

    /**
     * 获取更新物流日志
     * 兼容：中药 + 西药
     */
    @ApiOperation(value = "获取更新物流日志")
    @GetMapping("updateLogisticsLog/get")
    public ResultVO<List<LogisticOperateLogResponse>> getLogs(@RequestParam("orderSn") String orderSn) {
        List<LogisticOperateLogResponse> result = logisticCompanyService.getLogs(orderSn);
        return ResultVO.success(result);
    }

}
