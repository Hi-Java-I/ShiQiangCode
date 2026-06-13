package com.naiterui.ehp.bs.cms.modules.oms.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.entity.RefundOrder;
import com.naiterui.ehp.bs.cms.modules.oms.entity.ReturnGoodsOrderAuditLog;
import com.naiterui.ehp.bs.cms.modules.oms.feign.IOrderFeignClient;
import com.naiterui.ehp.bs.cms.modules.oms.service.IReturnGoodsOrderService;
import com.naiterui.ehp.bs.cms.modules.oms.vo.ReturnGoodsOrderVO;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Validated
@Api(tags = "退货管理")
@RestController
@RequestMapping("oms/return/order")
public class ReturnGoodsOrderController {
    @Autowired
    private IReturnGoodsOrderService returnGoodsOrderService;
    @Autowired
    private IOrderFeignClient orderFeignClient;

//    @SysLog("退货列表")
    @GetMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'oms:return:order:list')")
    public ResponseEntity<PageVO<ReturnGoodsOrderVO>> list(PageParamsVO pageParamsVO,
                                                           ReturnGoodsOrderVO returnGoodsOrder) {
        PageVO<ReturnGoodsOrderVO> pageVO = this.returnGoodsOrderService.queryPage(pageParamsVO, returnGoodsOrder);
        return ResponseEntity.ok(pageVO);
    }

//    @SysLog("退货详情")
    @GetMapping("/{orderId}")
    @PreAuthorize("hasPermission(authenticated,'oms:return:order:list')")
    public ResponseEntity<ReturnGoodsOrderVO> getReturnGoodsOrder(@PathVariable("orderId") Long orderId) {
        ReturnGoodsOrderVO returnGoodsOrder = this.returnGoodsOrderService.getReturnGoodsOrder(orderId);
        return ResponseEntity.ok(returnGoodsOrder);
    }

//    @SysLog("退款详情")
    @GetMapping("/refund/{orderId}")
    @PreAuthorize("hasPermission(authenticated,'oms:return:order:list')")
    public ResponseEntity<RefundOrder> getRefundOrder(@PathVariable("orderId") Long orderId) {
        RefundOrder refundOrder = this.returnGoodsOrderService.getRefundOrder(orderId);
        return ResponseEntity.ok(refundOrder);
    }

    @Deprecated
    @SysLog("退货审核记录")
//    @GetMapping("/audit/log/{orderId}")
    @PreAuthorize("hasPermission(authenticated,'oms:return:order:list')")
    public ResponseEntity<List<ReturnGoodsOrderAuditLog>> queryAuditLogs(@PathVariable("orderId") Long orderId) {
        List<ReturnGoodsOrderAuditLog> list = this.returnGoodsOrderService.queryAuditLogs(orderId);
        return ResponseEntity.ok(list);
    }

    @Deprecated
    @SysLog("退款审核")
    @GetMapping("/refund/audit/{orderId}/{status}")
    @PreAuthorize("hasPermission(authenticated,'oms:return:order:refund')")
    public ResponseEntity<Void> refundAudit(@PathVariable("orderId") Long orderId,
                                            @PathVariable("status") Integer status,
                                            @RequestParam(value = "remark", required = false) String remark) throws BusinessException {
        this.orderFeignClient.refundAudit(orderId, status, remark);
        return ResponseEntity.ok();
    }

}
