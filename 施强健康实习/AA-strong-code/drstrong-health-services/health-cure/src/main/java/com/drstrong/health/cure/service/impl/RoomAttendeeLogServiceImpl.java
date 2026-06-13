package com.drstrong.health.cure.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.cure.entity.RoomAttendeeLog;
import com.drstrong.health.cure.mapper.RoomAttendeeLogMapper;
import com.drstrong.health.cure.service.IRoomAttendeeLogService;
import com.drstrong.health.third.party.model.meeting.tencent.request.TencentRoomMemberCallbackRequest;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 会议房间出入记录表 服务实现类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-12-10
 */
@Service
public class RoomAttendeeLogServiceImpl extends ServiceImpl<RoomAttendeeLogMapper, RoomAttendeeLog> implements IRoomAttendeeLogService {

    @Override
    public void saveAttendeeLog(TencentRoomMemberCallbackRequest request) {
        RoomAttendeeLog roomAttendeeLog = new RoomAttendeeLog();
        roomAttendeeLog.setRoomId(request.getRoomId());
        roomAttendeeLog.setUserAccount(request.getOperator_Account());
        roomAttendeeLog.setAccountType(0);
        roomAttendeeLog.setAccountUcId(0L);
        roomAttendeeLog.setActionType(request.getType());
        roomAttendeeLog.setActionTime(request.getEventTime());
        roomAttendeeLog.setReason(request.getReason());
        roomAttendeeLog.setMemberListAccount(request.getMemberList_Account());
        roomAttendeeLog.setMemberCount(request.getMemberCount());
        this.save(roomAttendeeLog);
    }

    @Override
    public List<RoomAttendeeLog> queryRoomAttendeeLogListByRoomId(String roomId) {
        if (StrUtil.isEmpty(roomId)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<RoomAttendeeLog> wrapper = Wrappers.<RoomAttendeeLog>lambdaQuery()
                .eq(RoomAttendeeLog::getRoomId, roomId)
                .eq(RoomAttendeeLog::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }
}
