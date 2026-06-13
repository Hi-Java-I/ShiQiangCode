package com.drstrong.health.cure.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.cure.entity.VideoMeetingRoom;
import com.drstrong.health.cure.mapper.VideoMeetingRoomMapper;
import com.drstrong.health.cure.service.IVideoMeetingRoomService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * <p>
 * 会议room表 服务实现类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-12-10
 */
@Service
public class IVideoMeetingRoomServiceImpl extends ServiceImpl<VideoMeetingRoomMapper, VideoMeetingRoom> implements IVideoMeetingRoomService {

    @Override
    public void creatMeetingRoom(VideoMeetingRoom room) {
        this.save(room);
    }

    @Override
    public void updateRoomStatusByRoomId(String roomId, String roomStatus) {
        Wrapper<VideoMeetingRoom> updateWrapper = Wrappers.<VideoMeetingRoom>lambdaUpdate()
                .set(VideoMeetingRoom::getRoomStatus, roomStatus)
                .eq(VideoMeetingRoom::getRoomId, roomId)
                .eq(VideoMeetingRoom::getDelFlag, DelFlagEnum.NO.getValue());
        this.update(updateWrapper);
    }

    @Override
    public VideoMeetingRoom getByRoomId(String roomId) {
        LambdaQueryWrapper<VideoMeetingRoom> queryWrapper = new LambdaQueryWrapper<VideoMeetingRoom>().eq(VideoMeetingRoom::getRoomId, roomId)
                .eq(VideoMeetingRoom::getDelFlag, DelFlagEnum.NO.getValue())
                .last("limit 1");
        return this.getOne(queryWrapper);
    }

    @Override
    public VideoMeetingRoom getByBizIdAndBizType(String bizId, Integer bizType) {
        LambdaQueryWrapper<VideoMeetingRoom> queryWrapper = new LambdaQueryWrapper<VideoMeetingRoom>()
                .eq(VideoMeetingRoom::getBizId, bizId)
                .eq(VideoMeetingRoom::getBizType, bizType)
                .eq(VideoMeetingRoom::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(VideoMeetingRoom::getId)
                .last("limit 1");
        return this.getOne(queryWrapper);
    }

    @Override
    public List<VideoMeetingRoom> getListByBizIdAndBizType(String bizId, Integer bizType) {
        LambdaQueryWrapper<VideoMeetingRoom> queryWrapper = new LambdaQueryWrapper<VideoMeetingRoom>()
                .eq(VideoMeetingRoom::getBizId, bizId)
                .eq(VideoMeetingRoom::getBizType, bizType)
                .eq(VideoMeetingRoom::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(VideoMeetingRoom::getId);
        return this.list(queryWrapper);
    }
}
