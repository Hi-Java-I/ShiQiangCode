package com.naiterui.ehp.bs.cms.modules.oms.controller;


import com.drstrong.health.order.model.vo.LogisticOperateLogResponse;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.controller.AbstractController;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.oms.feign.IOrdeLogisticsClient;
import com.naiterui.ehp.bs.cms.modules.oms.feign.IOrderNewFeignClient;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 订单管理
 */
@Slf4j
@Validated
@Api(tags = "订单物流管理")
@RestController
@RequestMapping("oms/order/logistics")
public class OrderLogisticsController extends AbstractController {


    @Resource
    private IOrdeLogisticsClient ordeLogisticsClient;
    @Resource
    private IOrderNewFeignClient orderNewFeignClient;


    @SysLog("手动更新物流")
    @ApiOperation("手动更新物流")
    @GetMapping("/update")
    @PreAuthorize("hasPermission(authenticated,'oms:order:logistics:update')")
    public ResponseEntity update(@RequestParam("orderId") Long orderId) throws BusinessException {
        log.info("手动更新该订单物流信息参数 ->{}",orderId);
        this.ordeLogisticsClient.update(orderId);
        return ResponseEntity.ok();
    }

    @SysLog("新商城手动更新物流")
    @ApiOperation("新商城手动更新物流")
    @GetMapping("/updateLogistics")
    @PreAuthorize("hasPermission(authenticated,'oms:order:new:logistics:update')")
    public ResponseEntity updateLogistics(@RequestParam("orderSn") String orderSn) throws BusinessException {
        Long userId = UserUtils.getUser().getId();
        String userName = UserUtils.getUserName();
        log.info("新商城手动更新该订单物流信息参数 ->{}",orderSn);
        ResultVO<Void> voidResponseVO = this.orderNewFeignClient.updateLogistics(orderSn, userId, userName);
        if(voidResponseVO.isSuccess()){
            return ResponseEntity.ok();
        }
        return ResponseEntity.error(voidResponseVO.getMsg());
    }

    @ApiOperation(value = "获取更新物流日志")
    @GetMapping("updateLogisticsLog/get")
    public ResponseEntity getLogs(@RequestParam("orderSn") String orderSn) throws BusinessException {
        ResultVO<List<LogisticOperateLogResponse>> result = this.orderNewFeignClient.getLogs(orderSn);
        if(result.isSuccess()){
           return ResponseEntity.ok(result.getData());
        }
        return ResponseEntity.error(result.getMsg());
    }
}
