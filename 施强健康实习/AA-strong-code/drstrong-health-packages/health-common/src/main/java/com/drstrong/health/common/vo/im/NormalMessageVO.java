package com.drstrong.health.common.vo.im;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.StringSerializer;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * 普通消息VO（非自定义消息）
 * txt:文本;img:图片;audio:语音;video:视频
 *
 * @author lx
 * @date 2022/7/25 16:26
 */
@Data
public class NormalMessageVO {
    /**
     * 消息发送者
     */
    private String username;

    /**
     * 消息发送者角色，可选值
     * 茴茴 0患者；1医生；6BD; 7医助
     * 乐淘 1患者 2bd 3医助
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Integer roleId;

    /**
     * 消息内容，类型为文本时有值
     */
    private String content;

    /**
     * 消息类型，可选值 txt:文本;img:图片;audio:语音;video:视频;
     */
    private String type;

    /**
     * 媒体类消息url，类型为图片、语音、视频时有值
     */
    private String url;

    /**
     * 消息发送时间，格式：yyyy-MM-dd HH:mm:ss
     */
    private String createTime;

    /**
     * 语音消息的时长，只有语音才有值
     */
    private Integer duration;

    /**
     * 消息唯一标志
     */
    private String msgId;
}
