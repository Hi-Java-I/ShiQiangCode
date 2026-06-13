package cn.strong.letao.work.order.controller;

import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.model.request.invalid.FollowupReminderBdInvalidEventReq;
import cn.strong.letao.work.order.service.WorkOrderService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author: wuhuan
 * @decription:
 * @date: 2024/9/18 18:53
 */
@RestController
@RequestMapping("/xxlJob")
public class XxlJobController {

    @Resource
    private WorkOrderService workOrderService;


    @GetMapping("/followupReminderBdInvalidEvent")
    public String testFollowupReminderBdInvalidEvent(@RequestParam("orderId") Long orderId){
        FollowupReminderBdInvalidEventReq followupReminderBdInvalidEventReq = new FollowupReminderBdInvalidEventReq();
        followupReminderBdInvalidEventReq.setEventName("followupReminderBdInvalidEvent");
        followupReminderBdInvalidEventReq.setPrevHours(40);
        followupReminderBdInvalidEventReq.setOrderId(orderId);
        JSONObject paramJ = JSON.parseObject(JsonUtils.toJSONString(followupReminderBdInvalidEventReq));
        workOrderService.eventHandler(paramJ);
        return "success";
    }
}
