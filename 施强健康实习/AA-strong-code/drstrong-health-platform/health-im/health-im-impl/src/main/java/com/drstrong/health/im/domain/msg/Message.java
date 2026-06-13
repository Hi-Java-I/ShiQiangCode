package com.drstrong.health.im.domain.msg;

import lombok.Data;
import org.springframework.data.annotation.Id;

import java.io.Serializable;
import java.util.Map;

/**
 * 用于IM通讯的数据消息实体
 * 该实体最终对应的是一个JSON结构
 * 本期通讯考虑使用JSON，后期切换成ProtoclBuffer
 * <P>File name : Message.java </P>
 * <P>Author : zhouyanxin </P>
 * <P>Date : 2015年6月18日 </P>
 */
@Data
public class Message<T> implements Serializable {

    public static final int MESSAGE_VISUAL_TYPE_ALL = 0;

    /**
     * 系统消息标识-用户
     */
    public static final int SYS_MSG_TYPE_CONSUMER = 0;
    /**
     * 随机宣教KEY
     */
    public static final String EDUCACTION_KEY = "eduMessageKey";

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 7259564633980137695L;

    /**
     * 主键
     */
    @Id
    private String id;

    /**
     * 群组Id
     */
    private String groupId;

    /**
     * 标签群组Id
     */
    private String labelId;

    /**
     * 消息类型
     * 0：文本消息
     * 1：图片
     * 2：音频
     */
    private Integer type;

    /**
     * 发送者Id
     */
    private Chater from;

    /**
     * 接收者Id
     */
    private Chater to;

    /**
     * 医助端发送的接收着或者
     */
    private AsChater asTo;
    
    /**
     * 0：患者->医生和医药代表
     * 1：医生->患者和医药代表
     * 6：医药代表->患者和医生
     */
    private Integer relation;

    /**
     * 消息内容
     * 1、一段文字
     * 2、一个URL（图片、音频）
     * 3、药方
     */
    private T content;

    /**
     * 发送时间
     * 单位：毫秒
     */
    private Long sendTime;

    /**
     * 消息会话信息
     */
    private Map<String, Object> session;

    /**
     * 上条消息发送平台：<code>lastPlatform</code>
     */
    private Integer lastPlatform;

    /**
     * 消息可见级别：<code>temp</code>
     */
    private Integer visualType;

    /**
     * 系统消息标识
     */
    private Integer sysMsgType;

    /**
     * 临时信息
     */
    private Map<String, String> temp;

    /**
     * 扩展字段
     */
    private Map<String, Object> exd;

    /**
     * 此字段标志为使用im三方聊天后逻辑
     */
    private Boolean afterThreeIm;
    
    /**
     * 构造函数(消息初始化可见等级为：全部可见,默认为用户消息)
     */
    public Message() {
        super();
        this.visualType = MESSAGE_VISUAL_TYPE_ALL;
        this.sysMsgType = SYS_MSG_TYPE_CONSUMER;
    }
}
