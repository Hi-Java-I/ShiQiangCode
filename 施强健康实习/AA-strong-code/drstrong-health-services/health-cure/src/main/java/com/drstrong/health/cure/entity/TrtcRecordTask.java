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
 * TRTC 录制任务表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2025-12-16
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("t_trtc_record_task")
public class TrtcRecordTask implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 业务ID
     */
    private String bizId;

    /**
     * 房间ID
     */
    private String roomId;

    /**
     * 房间ID类型（0:string 1:number）
     */
    private Integer roomIdType;

    /**
     * TRTC 返回的录制 TaskId
     */
    private String taskId;

    /**
     * 录制机器人 UserId
     */
    private String recordUserId;

    /**
     * 录制类型 1-纯音频合流 2-音视频
     */
    private Integer recordType;

    /**
     * 状态 0-初始化 1-录制中 2-已结束 3-异常
     */
    private Integer recordStatus;

    /**
     * 录制开始时间
     */
    private LocalDateTime startTime;

    /**
     * 录制结束时间
     */
    private LocalDateTime endTime;

    /**
     * 文件地址
     */
    private String fileUrl;

    /**
     * 文件时长
     */
    private Integer duration;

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
