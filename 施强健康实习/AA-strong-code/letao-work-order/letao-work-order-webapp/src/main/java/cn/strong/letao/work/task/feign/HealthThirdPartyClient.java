package cn.strong.letao.work.task.feign;

import cn.strong.letao.work.order.model.request.health.BacklogRequest;
import com.alibaba.fastjson.JSONObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "health-third-party", url = "${healthThirdPartyClient.url}")
public interface HealthThirdPartyClient {

    @PostMapping(value = "/generic/addBacklogAndMessage")
    JSONObject addBacklogAndMessage(@RequestBody BacklogRequest backlogRequest);
}
