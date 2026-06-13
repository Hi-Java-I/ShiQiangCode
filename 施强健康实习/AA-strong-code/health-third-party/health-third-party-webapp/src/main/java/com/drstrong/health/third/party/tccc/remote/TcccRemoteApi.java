package com.drstrong.health.third.party.tccc.remote;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.tccc.CallDetailRecordVO;
import com.drstrong.health.third.party.config.RouteFeignHeaderConfig;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.annotation.Route;
import com.drstrong.health.third.party.tccc.response.CallBackResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


@FeignClient(name = ServiceNameConstants.MESSAGE, url = "${feign.url.message}", configuration = RouteFeignHeaderConfig.class)
public interface TcccRemoteApi {


    @Route(callbackType = RouteConstant.CALLBACK_TYPE_TCCC_CDR)
    @ApiOperation("TCCC回调")
    @PostMapping("/inner/tccc/data-push/callback")
    CallBackResponse callback(@RequestBody RouteCallbackRequest request);

    /**
     * 根据 tccc_session_id 查询通话记录
     *
     * @param sessionId 腾讯云呼叫中心会话id
     * @return 通话记录详情
     */
    @ApiOperation("根据 tccc_session_id 查询通话记录")
    @GetMapping("/inner/tccc/queryBySessionId")
    Result<CallDetailRecordVO> getBySessionId(@RequestParam("sessionId") String sessionId);

}
