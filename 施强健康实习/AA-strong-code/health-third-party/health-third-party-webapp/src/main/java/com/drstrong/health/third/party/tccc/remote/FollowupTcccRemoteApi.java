package com.drstrong.health.third.party.tccc.remote;

import cn.strong.common.base.Result;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.third.party.config.RouteFeignHeaderConfig;
import com.drstrong.health.third.party.tccc.response.CallBackResponse;
import com.drstrong.health.third.party.tccc.response.FollowupCallAudioResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 随访系统虚拟电话Api
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:42 2024/12/11
 * @description ：随访系统虚拟电话Api
 */
@FeignClient(name = "strong-hospital-message",path = "/inner/tccc", url = "${feign.url.hospital.message:}", configuration = RouteFeignHeaderConfig.class)
public interface FollowupTcccRemoteApi {

    @PostMapping("/data-push/callback")
    CallBackResponse callback(@RequestParam("action") String action, @RequestBody Map<String, Object> params);

    @GetMapping("/queryBySessionId")
    Result<FollowupCallAudioResponse> getFollowBySessionId(@RequestParam("sessionId") String sessionId);
}
