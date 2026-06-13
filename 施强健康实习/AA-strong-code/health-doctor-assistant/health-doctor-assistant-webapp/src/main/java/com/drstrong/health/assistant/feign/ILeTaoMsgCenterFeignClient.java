package com.drstrong.health.assistant.feign;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.bo.AddUserUnReadRequestBO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@FeignClient(name = "${letao.msg.center.feign.client.service-name}", url = "${letao.msg.center.feign.client.url}")
public interface ILeTaoMsgCenterFeignClient {

    /**
     * 新增用户日程未读数
     *
     * @param request
     * @return
     */
    @PostMapping(value = "/msg/internal/addUserDayUnRead")
    JSONObject addUserDayUnRead(@RequestBody AddUserUnReadRequestBO request);

}
