package com.naiterui.ehp.bs.patient.prodocl;

import java.io.Serializable;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;

/**
 * 用于IM通讯的数据消息实体
 * 该实体最终对应的是一个JSON结构
 * 本期通讯考虑使用JSON，后期切换成ProtoclBuffer
 * <P>File name : Message.java </P>
 * <P>Author : zhouyanxin </P>
 * <P>Date : 2015年6月18日 </P>
 */
public class Message<T> implements IChecker, Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 7259564633980137695L;

    /**
     * LOGGER
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(Message.class);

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
     * 0：患者2医生
     * 1：医生2患者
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
     * 检测消息属性的完整性和正确性
     * Message.selfValidate()<BR>
     * <P>Author : zhouyanxin </P>
     * <P>Date : 2015年6月22日 </P>
     * @return
     */
    @Override
    public boolean selfValidate() {

        // 消息基本属性检测
        boolean available = this.from.selfValidate() && this.to.selfValidate() && (this.sendTime != null && this.sendTime > 0)
                && this.content != null;
        if (!available) {
            LOGGER.error("message attribute [sendTime] or [content] is invalid. {}, {}", this.sendTime, this.content);
        }

        // 消息类型如果不是文本消息，将根据各自定义的检测方法进行完整性和正确性的检测
        if (this.content instanceof String) {
            return available;
        } else {
            return available && ((IChecker) this.content).selfValidate();
        }
    }

    /**
     * @return int 取得域 type 的方法。
     */
    public int getType() {
        return this.type;
    }

    /**
     * @param type 对域 type 的设置方法.
     */
    public void setType(int type) {
        this.type = type;
    }

    /**
     * @return User 取得域 from 的方法。
     */
    public Chater getFrom() {
        return this.from;
    }

    /**
     * @param from 对域 from 的设置方法.
     */
    public void setFrom(Chater from) {
        this.from = from;
    }

    /**
     * @return User 取得域 to 的方法。
     */
    public Chater getTo() {
        return this.to;
    }

    /**
     * @param to 对域 to 的设置方法.
     */
    public void setTo(Chater to) {
        this.to = to;
    }

    /**
     * @return Integer 取得域 relation 的方法。
     */
    public Integer getRelation() {
        return this.relation;
    }

    /**
     * @param relation 对域 relation 的设置方法.
     */
    public void setRelation(Integer relation) {
        this.relation = relation;
    }

    /**
     * @return T 取得域 content 的方法。
     */
    public T getContent() {
        return this.content;
    }

    /**
     * @param content 对域 content 的设置方法.
     */
    public void setContent(T content) {
        this.content = content;
    }

    /**
     * @return Long 取得域 sendTime 的方法。
     */
    public Long getSendTime() {
        return this.sendTime;
    }

    /**
     * @param sendTime 对域 sendTime 的设置方法.
     */
    public void setSendTime(Long sendTime) {
        this.sendTime = sendTime;
    }
}
