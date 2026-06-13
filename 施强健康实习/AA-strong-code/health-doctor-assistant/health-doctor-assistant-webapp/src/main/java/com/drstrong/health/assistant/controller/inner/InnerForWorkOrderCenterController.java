package com.drstrong.health.assistant.controller.inner;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.constants.TenantIdEnum;
import cn.strong.letao.work.order.model.dto.ToBePayDealDto;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.service.ForWorkOrderCenterService;
import com.drstrong.health.common.vo.im.WorkOrderGroupVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/inner/for-work-order-center")
@Slf4j
public class InnerForWorkOrderCenterController {

    @Resource
    private ForWorkOrderCenterService workOrderCenterService;

    @Resource
    private IWorkOrderCenterFeignClient workOrderCenterFeignClient;

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @PostMapping("/getToBePayDealDtos")
    public List<ToBePayDealDto> getToBePayDealDtos(@RequestBody List<ToBePayDealDto> toBePayDealDtos) {
        log.info("待支付BD是否沟通 toBePayDealDtos:{}", JSONObject.toJSONString(toBePayDealDtos));
        return workOrderCenterService.getToBePayDealDtos(toBePayDealDtos);
    }

    @PostMapping("/work-order/query/list")
    public List<WorkOrderInfoResp> queryWorkOrderList(@RequestBody QueryWorkOrderListReq request) {
        log.info("查询工单列表 QueryWorkOrderListReq:{}", JSONObject.toJSONString(request));
        request.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
        return workOrderCenterFeignClient.queryList(request).getData();
    }

    @GetMapping(value = "/workOrder/query/queryById")
    public WorkOrderInfoRespDto queryWorkOrderById(@RequestParam("id") Long id) {
        return workOrderCenterFeignPlus.queryWorkOrderById(id);
    }

    @ApiOperation("根据工单ID查询各个群组ID")
    @GetMapping(value = "/workOrder/queryGroupIds")
    public WorkOrderGroupVO queryWorkOrderGroupIds(@RequestParam("workOrderId") Long workOrderId) {
        log.info("根据工单ID查询各个群组ID queryWorkOrderGroupIds, workOrderId:{}", workOrderId);
        return workOrderCenterService.queryWorkOrderGroupIds(workOrderId);
    }

    @PostMapping("/workOrder/query/queryByIds")
    public List<WorkOrderInfoRespDto> queryWorkOrderByIds(@RequestBody List<Long> ids) {
        return workOrderCenterFeignPlus.queryWorkOrderByIds(ids);
    }

    @PostMapping("/workOrder/query/queryByDoctorAndPatient")
    public Result<List<WorkOrderInfoRespDto>> queryWorkOrderByDoctorAndPatient(@RequestBody QueryWorkOrderReq request){
        return workOrderCenterFeignClient.queryWorkOrderByDoctorAndPatient(request);
    }

}
