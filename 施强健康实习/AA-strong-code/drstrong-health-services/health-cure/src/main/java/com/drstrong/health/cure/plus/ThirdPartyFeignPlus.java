package com.drstrong.health.cure.plus;


import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.meeting.tencent.request.QueryRoomMemberRequest;
import com.drstrong.health.third.party.model.meeting.tencent.request.RoomIdDTO;
import com.drstrong.health.third.party.model.meeting.tencent.request.RoomMeetingCreateRequest;
import com.drstrong.health.third.party.model.meeting.tencent.request.StartRecordingRequest;
import com.drstrong.health.third.party.model.meeting.tencent.response.RoomMemberInfoResponse;
import com.drstrong.health.third.party.model.meeting.tencent.response.RoomRecordingResponse;
import com.drstrong.health.third.party.model.push.getui.request.SingleCidRequest;
import com.drstrong.health.third.party.remote.api.push.getui.GeTuiPushRemoteApi;
import com.drstrong.health.third.party.remote.api.room.tencent.TencentAccountRemoteApi;
import com.drstrong.health.third.party.remote.api.room.tencent.TencentRoomRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;


@Component
@Slf4j
public class ThirdPartyFeignPlus {

    @Resource
    private TencentAccountRemoteApi tencentAccountRemoteApi;

    @Resource
    private TencentRoomRemoteApi tencentRoomRemoteApi;

    @Resource
    private GeTuiPushRemoteApi geTuiPushRemoteApi;

    public void createRoom(RoomMeetingCreateRequest req) {
        log.info("创建腾讯会议入参：{}", JSON.toJSONString(req));
        try {
            Result<Void> result = tencentRoomRemoteApi.createRoom(req);
            log.info("创建腾讯会议结果，result:{}", result);
        } catch (Exception e) {
            log.error("创建腾讯会议异常", e);
        }
    }

    public void destroyRoom(RoomIdDTO roomIdDTO) {
        log.info("解散腾讯会议入参：{}", JSON.toJSONString(roomIdDTO));
        try {
            Result<Void> result = tencentRoomRemoteApi.destroyRoom(roomIdDTO);
            log.info("解散腾讯会议结果，result:{}", result);
        } catch (Exception e) {
            log.error("解散腾讯会议异常", e);
        }
    }

    public RoomMemberInfoResponse getRoomMemberList(QueryRoomMemberRequest request) {
        log.info("查询会议群成员信息param:{}", JSONUtil.toJsonStr(request));
        RoomMemberInfoResponse vo = new RoomMemberInfoResponse();
        try {
            Result<RoomMemberInfoResponse> result = tencentRoomRemoteApi.getRoomMemberList(request);
            if (result.isSuccess() && ObjectUtil.isNotNull(result.getData())) {
                log.info("查询腾讯room成员信息成功,result:{}", result);
                vo = result.getData();
            } else {
                log.error("查询腾讯room成员信息异常,result:{}", result);
            }
        } catch (Exception e) {
            log.error("查询腾讯room成员信息异常：request:{}, error:{}", request, e);
        }
        return vo;
    }

    public RoomRecordingResponse startRoomRecording(StartRecordingRequest req) {
        log.info("开始录制腾讯会议入参：{}", JSON.toJSONString(req));
        try {
            Result<RoomRecordingResponse> result = tencentRoomRemoteApi.startRoomRecording(req);
            log.info("开始录制视频结果，result:{}", result);
            if (result.isSuccess() && ObjectUtil.isNotNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("开始录制腾讯会议视频异常", e);
        }
        return null;
    }

    public RoomRecordingResponse stopRecording(String taskId) {
        log.info("结束录制腾讯会议入参：{}", taskId);
        try {
            Result<RoomRecordingResponse> result = tencentRoomRemoteApi.stopRecording(taskId);
            log.info("结束录制腾讯会议视频结果，result:{}", result);
            if (result.isSuccess() && ObjectUtil.isNotNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("结束录制腾讯会议视频异常", e);
        }
        return null;
    }

    public void singleCid(SingleCidRequest singleCidRequest) {
        try {
            log.info("调用三方个推通知接口 singleCidRequest:{}", JSON.toJSONString(singleCidRequest));
            Result<Void> result = geTuiPushRemoteApi.singleCid(singleCidRequest);
            log.info("调用三方个推通知接口 result:{}", result);
        } catch (Exception e) {
            log.error("三方个推通知接口调用异常,e:", e);
        }
    }
}
