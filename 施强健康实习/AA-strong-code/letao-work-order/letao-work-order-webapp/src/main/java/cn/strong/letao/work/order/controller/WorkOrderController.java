package cn.strong.letao.work.order.controller;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.service.WorkOrderService;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 工单请求接口
 */
@Api(tags = "工单事件处理")
@RestController
    @RequestMapping("/api/workOrder/event")
public class WorkOrderController {
    @Resource
    private WorkOrderService workOrderService;

    @PostMapping
    public Result syncEvent(@RequestBody JSONObject request){
        return Result.ok(workOrderService.eventHandler(request));
    }

    @PostMapping("async")
    public Result asyncEvent(@RequestBody JSONObject request){
        return Result.ok(workOrderService.asyncEventHandler(request));
    }

}
