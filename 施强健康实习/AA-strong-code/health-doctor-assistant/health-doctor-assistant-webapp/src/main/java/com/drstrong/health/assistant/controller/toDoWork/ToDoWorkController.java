package com.drstrong.health.assistant.controller.toDoWork;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.controller.toDoWork.factory.DoWorkFactory;
import com.drstrong.health.assistant.controller.toDoWork.factory.WorkOrderDataDealHandle;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.remote.api.toDoWork.ToDoWorkRemoteApi;
import com.drstrong.health.assistant.service.toDoWork.ToDoWorkStrategyService;
import com.drstrong.health.assistant.service.toDoWork.factory.ToDoWorkStrategyFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author huangpeng
 * @description ToDoWorkController
 * @since 2024/4/15
 */
@Slf4j
@RestController
@RequestMapping("/inner/doctor-assistant/todowork")
public class ToDoWorkController implements ToDoWorkRemoteApi {

    @Resource
    private IWorkOrderCenterFeignClient iWorkOrderCenterFeignClient;

    @Override
    public void complete(WorkOrderBusinessType businessType, String workOrderId) {
        ToDoWorkStrategyService handler = ToDoWorkStrategyFactory.getHandler(businessType);
        if (Objects.nonNull(handler)) {
            handler.complete(workOrderId);
        }
    }

    @Override
    public void deal(WorkOrderBusinessType businessType, String workOrderId) {
        ToDoWorkStrategyService handler = ToDoWorkStrategyFactory.getHandler(businessType);
        if (Objects.nonNull(handler)) {
            handler.deal(workOrderId);
        }
    }

    @Override
    public void invalid(WorkOrderBusinessType businessType, String workOrderId) {
        ToDoWorkStrategyService handler = ToDoWorkStrategyFactory.getHandler(businessType);
        if (Objects.nonNull(handler)) {
            handler.invalid(workOrderId);
        }
    }

    @Override
    public void create(WorkOrderBusinessType businessType, String workOrderId) {
        log.info("接收到中台工单创建bd代办请求 businessType={},workOrderId={}", JSON.toJSONString(businessType),workOrderId);
        Result<WorkOrderInfoResp> result = iWorkOrderCenterFeignClient.getById(Long.valueOf(workOrderId));
        log.info("中台接口调用【iWorkOrderCenterFeignClient.getById】={}",JSON.toJSONString(result));
        if (!result.getSuccess()) {
            log.error("中台接口调用失败【iWorkOrderCenterFeignClient.getById】 message={}", result.getMessage());
            return;
        }
        WorkOrderDataDealHandle workOrderDataDealHandle = DoWorkFactory.getHandler(businessType);
        workOrderDataDealHandle.doWork(result.getData(), businessType);
    }
}
