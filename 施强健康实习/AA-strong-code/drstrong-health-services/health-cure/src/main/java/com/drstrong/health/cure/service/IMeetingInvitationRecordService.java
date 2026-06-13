package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.cure.entity.MeetingInvitationRecord;

import java.util.List;

/**
 * <p>
 * 会议邀请记录表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2025-12-10
 */
public interface IMeetingInvitationRecordService extends IService<MeetingInvitationRecord> {

    /**
     * 查询最新一次邀请记录
     *
     * @param roomId
     * @param inviterId
     * @param inviterRole
     * @return
     */
    List<MeetingInvitationRecord> getByRoomIdAndInviterId(String roomId, Long inviterId, Integer inviterRole);
}
