package com.drstrong.health.cure.entity;

import cn.strong.mybatis.model.MyBatisPlusBaseModel;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 会议room表
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-12-10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("video_meeting_room")
public class VideoMeetingRoom implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 腾讯云房间ID(最长48字节)
     */
    private String roomId;

    /**
     * 业务类型: 1:视频会议问诊
     */
    private Integer bizType;

    /**
     * 业务关联ID
     */
    private String bizId;

    /**
     * 房间名称
     */
    private String roomName;

    /**
     * 房间类型: Conference
     */
    private String roomType;

    /**
     * 最大房间成员数量
     */
    private Integer maxMemberCount;

    /**
     * 预定会议开始时间
     */
    private LocalDateTime scheduleStartTime;

    /**
     * 预定会议结束时间
     */
    private LocalDateTime scheduleEndTime;

    /**
     * 实际开始时间
     */
    private LocalDateTime actualStartTime;

    /**
     * 实际结束时间
     */
    private LocalDateTime actualEndTime;

    /**
     * 全体禁画
     */
    private Boolean isVideoDisabled;

    /**
     * 全体禁音
     */
    private Boolean isAudioDisabled;

    /**
     * 禁止所有成员发文本消息
     */
    private Boolean isMessageDisabled;

    /**
     * 禁止屏幕共享
     */
    private Boolean isScreenSharingDisabled;

    /**
     * 禁止云录制
     */
    private Boolean isCloudRecordingDisabled;

    /**
     * 是否支持麦位
     */
    private Boolean isSeatEnabled;

    /**
     * 最大麦位数
     */
    private Integer maxSeatCount;

    /**
     * 麦位模式: FreeToTake(自由上麦), ApplyToTake(申请上麦)
     */
    private String takeSeatMode;

    /**
     * 是否启用密码
     */
    private Boolean isPasswordEnabled;

    /**
     * 房间密码
     */
    private String password;

    /**
     * 腾讯云房间状态: None, NotStarted, Running, Finished
     */
    private String roomStatus;

    /**
     * 自定义信息(最长500字节)
     */
    private String customInfo;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    private Integer delFlag;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

}
