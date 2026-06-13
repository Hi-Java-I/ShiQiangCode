package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 会议邀请记录表
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-12-10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("meeting_invitation_record")
public class MeetingInvitationRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 会议房间ID
     */
    private String roomId;

    /**
     * 邀请人ID
     */
    private Long inviterId;

    /**
     * 邀请人角色类型：0-系统 1-医生 2-患者
     */
    private Integer inviterRole;

    /**
     * 被邀请人ID
     */
    private Long inviteeId;

    /**
     * 被邀请人角色类型：0-系统 1-医生 2-患者
     */
    private Integer inviteeRole;

    /**
     * 邀请时间
     */
    private LocalDateTime inviteTime;

    /**
     * 邀请状态：0-待处理，1-已接受，2-已拒绝，3-已过期
     */
    private Integer inviteStatus;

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
