package com.drstrong.health.message.tccc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * <p>
 * 通话记录录音
 * </p>
 *
 * @author lx
 * @since 2023-02-01
 */
@Data
@TableName("call_detail_record_audio")
public class CallDetailRecordAudio implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 腾讯云呼叫中心会话id
     */
    private String tcccSessionId;

    /**
     * 腾讯云呼叫中心录音记录id
     */
    private String tcccRecordId;

    /**
     * 录音创建时间
     */
    private Date audioCreateTime;

    /**
     * 录音 URL 地址
     */
    private String audioUrl;

    /**
     * 被录音的对象(用户侧为手机号，坐席为邮箱）
     */
    private String endPointUser;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 删除标记：0未删除，1已删除
     */
    @TableLogic
    private Integer deleteFlag;

    /**
     * 乐观锁
     */
    private Integer version;

}
