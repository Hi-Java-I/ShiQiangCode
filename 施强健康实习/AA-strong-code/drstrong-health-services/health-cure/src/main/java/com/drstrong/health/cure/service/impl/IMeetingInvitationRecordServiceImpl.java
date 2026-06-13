package com.drstrong.health.cure.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.cure.entity.MeetingInvitationRecord;
import com.drstrong.health.cure.mapper.MeetingInvitationRecordMapper;
import com.drstrong.health.cure.service.IMeetingInvitationRecordService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 会议邀请记录表 服务实现类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-12-10
 */
@Service
public class IMeetingInvitationRecordServiceImpl extends ServiceImpl<MeetingInvitationRecordMapper, MeetingInvitationRecord> implements IMeetingInvitationRecordService {

    @Override
    public List<MeetingInvitationRecord> getByRoomIdAndInviterId(String roomId, Long inviterId, Integer inviterRole) {
        LambdaQueryWrapper<MeetingInvitationRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MeetingInvitationRecord::getRoomId, roomId)
                .eq(MeetingInvitationRecord::getInviterId, inviterId)
                .eq(MeetingInvitationRecord::getInviterRole, inviterRole)
                .eq(MeetingInvitationRecord::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(MeetingInvitationRecord::getId);
        return list(queryWrapper);
    }
}
