package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 会议房间出入记录表
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-12-10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("room_attendee_log")
public class RoomAttendeeLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 腾讯云房间ID
     */
    private String roomId;

    /**
     * 用户腾讯云账号
     */
    private String userAccount;

    /**
     * 账号类型
     */
    private Integer accountType;

    /**
     * 账号ucId
     */
    private Long accountUcId;

    /**
     * 动作类型: ENTER(进入), EXIT(离开), KICKED(被踢), DISCONNECT(网络中断), RECONNECT(重连)
     */
    private String actionType;

    /**
     * 房间人数
     */
    private Integer memberCount;

    /**
     * 房间人数
     */
    @TableField(value = "member_list_account", typeHandler = JacksonTypeHandler.class)
    private List<String> memberListAccount;

    /**
     * 动作发生时间
     */
    private Long actionTime;

    /**
     * 离开原因
     */
    private String reason;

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
