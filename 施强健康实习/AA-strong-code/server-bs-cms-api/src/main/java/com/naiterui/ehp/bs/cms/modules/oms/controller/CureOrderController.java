package com.naiterui.ehp.bs.cms.modules.oms.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.dto.request.CureReserveOrderRequest;
import com.naiterui.ehp.bs.cms.modules.oms.dto.request.HospitalAppointmentStatisticsRequest;
import com.naiterui.ehp.bs.cms.modules.oms.feign.ConsultOrderFeignClient;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.PageResult;
import com.naiterui.ehp.bs.cms.modules.oms.service.ICureReserveOrderService;
import com.naiterui.ehp.bs.cms.modules.oms.service.ICureServicePackOrderService;
import com.naiterui.ehp.bs.cms.modules.oms.vo.CureReserveOrderNewVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.CureReserveOrderStatisticsVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.CureServicePackOrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author xialiang
 * @Description
 * @date Created in 19:22 2021/9/15
 */
@Slf4j
@Validated
@Api(tags = "诊疗预约订单管理")
@RestController
@RequestMapping(value = "/oms/cure/order")
public class CureOrderController {

    @Autowired
    ICureReserveOrderService cureReserveOrderService;
    @Autowired
    ICureServicePackOrderService cureServicePackOrderService;
    @Autowired
    ConsultOrderFeignClient consultOrderFeignClient;

    @SysLog("预约订单列表")
    @GetMapping(value = "/reserve/list")
    @ApiOperation("服务包预约订单列表")
    @PreAuthorize("hasPermission(authenticated,'oms:order:list')")
    public ResponseEntity<PageVO<CureReserveOrderNewVO>> list(NewPageParamsVO pageParamsVO, CureReserveOrderRequest cureReserveOrderRequest) {
//        PageVO<CureReserveOrder> page = cureReserveOrderService.queryPage(pageParamsVO, cureReserveOrderRequest);
        PageResult<CureReserveOrderNewVO> cureReserveOrderList = consultOrderFeignClient.queryPage(pageParamsVO.getPageNo(), pageParamsVO.getPageSize(), cureReserveOrderRequest);
        PageVO<CureReserveOrderNewVO> page = new PageVO<CureReserveOrderNewVO>(cureReserveOrderList.getList(), (long) cureReserveOrderList.getTotalCount(), pageParamsVO.getPageSize(),pageParamsVO.getPageNo());
        return ResponseEntity.ok(page);
    }

    @SysLog("服务包订单列表")
    @GetMapping(value = "/service-pack/list")
    @ApiOperation("服务包订单列表")
    @PreAuthorize("hasPermission(authenticated,'oms:order:list')")
    public ResponseEntity<PageVO<CureServicePackOrderVO>> servicePackList(NewPageParamsVO pageParamsVO, CureServicePackOrderVO cureReserveOrderVO) {
        PageVO<CureServicePackOrderVO> page = cureServicePackOrderService.queryPage(pageParamsVO, cureReserveOrderVO);
        return ResponseEntity.ok(page);
    }

    @SysLog("预约订单详情")
    @GetMapping(value = "/reserve/detail")
    @ApiOperation("服务包预约订单详情")
    @PreAuthorize("hasPermission(authenticated,'oms:order:list')")
    public ResponseEntity<CureReserveOrderNewVO> detail(Long id) {
//        return ResponseEntity.ok(cureReserveOrderService.detail(id));
        return ResponseEntity.ok(consultOrderFeignClient.detail(id));
    }

    @SysLog("预约挂号统计列表")
    @GetMapping("/appointment/statistics")
    @ApiOperation(value = "预约挂号统计", httpMethod = "GET")
    @PreAuthorize("hasPermission(authenticated,'oms:appoint:statistics:list')")
    public ResponseEntity<List<CureReserveOrderStatisticsVO>> queryAppointRegisterstatistics(HospitalAppointmentStatisticsRequest request) {
        return ResponseEntity.ok(cureReserveOrderService.queryAppointRegisterstatistics(request));
    }
}
