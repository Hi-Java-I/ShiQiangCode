package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.cure.entity.RoomAttendeeLog;
import com.drstrong.health.third.party.model.meeting.tencent.request.TencentRoomMemberCallbackRequest;

import java.util.List;

/**
 * <p>
 * 会议房间出入记录表 服务类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-12-10
 */
public interface IRoomAttendeeLogService extends IService<RoomAttendeeLog> {

    /**
     * 保存记录
     *
     * @param request
     */
    void saveAttendeeLog(TencentRoomMemberCallbackRequest request);

    /**
     * 根据房间id查询记录
     *
     * @param roomId
     * @return
     */
    List<RoomAttendeeLog> queryRoomAttendeeLogListByRoomId(String roomId);
}
