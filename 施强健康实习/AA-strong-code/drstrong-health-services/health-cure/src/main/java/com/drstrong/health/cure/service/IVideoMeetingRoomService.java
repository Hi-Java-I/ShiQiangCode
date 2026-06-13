package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.cure.entity.VideoMeetingRoom;

import java.util.List;

/**
 * <p>
 * 会议room表 服务类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-12-10
 */
public interface IVideoMeetingRoomService extends IService<VideoMeetingRoom> {

    /**
     * 创建会议(需回调更新状态)
     *
     * @param room
     */
    void creatMeetingRoom(VideoMeetingRoom room);

    /**
     * 更新会议房间状态
     *
     * @param roomId
     * @param roomStatus
     */
    void updateRoomStatusByRoomId(String roomId, String roomStatus);


    /**
     * 通过roomId查询
     *
     * @param roomId
     * @return
     */
    VideoMeetingRoom getByRoomId(String roomId);

    /**
     * 通过业务id和业务类型查询
     *
     * @param bizId
     * @param bizType
     * @return
     */
    VideoMeetingRoom getByBizIdAndBizType(String bizId, Integer bizType);

    /**
     *
     * @param bizId
     * @param bizType
     * @return
     */
    List<VideoMeetingRoom> getListByBizIdAndBizType(String bizId, Integer bizType);

}
