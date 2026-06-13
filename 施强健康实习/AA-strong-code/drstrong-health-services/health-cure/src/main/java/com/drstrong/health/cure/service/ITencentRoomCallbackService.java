package com.drstrong.health.cure.service;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.meeting.tencent.request.RecordingCallbackRequest;
import com.drstrong.health.third.party.model.meeting.tencent.request.TencentRoomCallbackRequest;
import com.drstrong.health.third.party.model.meeting.tencent.request.TencentRoomMemberCallbackRequest;

/**
 * <p>
 * 会议room表 服务类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-12-10
 */
public interface ITencentRoomCallbackService {

    /**
     * 房间时间回调
     *
     * @param request
     */
    Result<Void> roomActionCallback(TencentRoomCallbackRequest request);

    /**
     * 房间成员时间回调
     *
     * @param request
     */
    Result<Void> roomMemberActionCallback(TencentRoomMemberCallbackRequest request);

    /**
     * 录制回调
     *
     * @param request
     * @return
     */
    Result<Void> roomRecordingActionCallback(RecordingCallbackRequest request);
}
