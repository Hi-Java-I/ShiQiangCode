package com.drstrong.health.assistant.remote.api.toDoWork;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import com.drstrong.health.common.constant.ServiceNameConstants;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author huangpeng
 * @description ToDoWorkRemoteApi
 * @since 2024/4/15
 */
@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner/doctor-assistant/todowork")
public interface ToDoWorkRemoteApi {

    @GetMapping("/complete")
    void complete(@RequestParam("businessType") WorkOrderBusinessType businessType, @RequestParam("workOrderId") String workOrderId);

    @GetMapping("/deal")
    void deal(@RequestParam("businessType") WorkOrderBusinessType businessType, @RequestParam("workOrderId") String workOrderId);

    @GetMapping("/invalid")
    void invalid(@RequestParam("businessType") WorkOrderBusinessType businessType, @RequestParam("workOrderId") String workOrderId);

    @GetMapping("/create")
    void create(@RequestParam("businessType") WorkOrderBusinessType businessType, @RequestParam("workOrderId") String workOrderId);
}
