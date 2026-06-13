package com.drstrong.health.cure.controller.cure.inner;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.cure.service.ITencentRoomCallbackService;
import com.drstrong.health.third.party.model.meeting.tencent.request.RecordingCallbackRequest;
import com.drstrong.health.third.party.model.meeting.tencent.request.TencentRoomCallbackRequest;
import com.drstrong.health.third.party.model.meeting.tencent.request.TencentRoomMemberCallbackRequest;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;


@RestController
@RequestMapping("/inner/cure/tencent")
@Api(tags = "会议回调")
@Slf4j
public class InnerConsultRoomController {

    @Resource
    private ITencentRoomCallbackService roomCallbackService;

    @PostMapping("/room/receive/route")
    public Result<Void> tencentRoomResultReceive(@RequestBody RouteCallbackRequest routeCallbackRequest) {
        TencentRoomCallbackRequest request = new ObjectMapper().convertValue(routeCallbackRequest.getRequest(), TencentRoomCallbackRequest.class);
        return roomCallbackService.roomActionCallback(request);
    }

    @PostMapping("/room/member/receive/route")
    public Result<Void> tencentRoomMemberResultReceive(@RequestBody RouteCallbackRequest routeCallbackRequest) {
        TencentRoomMemberCallbackRequest request = new ObjectMapper().convertValue(routeCallbackRequest.getRequest(), TencentRoomMemberCallbackRequest.class);
        return roomCallbackService.roomMemberActionCallback(request);
    }

    @PostMapping("/room/recording/receive/route")
    public Result<Void> tencentRoomRecordingResultReceive(@RequestBody RouteCallbackRequest routeCallbackRequest) {
        RecordingCallbackRequest request = new ObjectMapper().convertValue(routeCallbackRequest.getRequest(), RecordingCallbackRequest.class);
        return roomCallbackService.roomRecordingActionCallback(request);
    }
}
