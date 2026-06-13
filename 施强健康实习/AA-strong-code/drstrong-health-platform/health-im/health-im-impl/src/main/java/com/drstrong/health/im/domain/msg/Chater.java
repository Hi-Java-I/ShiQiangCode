package com.drstrong.health.im.domain.msg;

import org.springframework.data.mongodb.core.mapping.Field;

import java.io.Serializable;

/**
 * 消息中的用户信息部分
 * <P>File name : User.java </P>
 * <P>Author : zhouyanxin </P>
 * <P>Date : 2015年6月19日 </P>
 */
public class Chater implements IChecker, Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 7975222923207811935L;

    /**
     * 用户Id
     */
    @Field(value = "id")
    private Long id;

    private String name;

    /**
     * 构造函数
     */
    public Chater() {
        super();
    }

    /**
     * 构造函数
     * @param id
     */
    public Chater(Long id) {
        super();
        this.id = id;
    }

    /**
     * 构造函数
     * @param id
     */
    public Chater(Long id, String name) {
        super();
        this.id = id;
        this.name = name;
    }

    /**
     * @return Long 取得域 id 的方法。
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id 对域 id 的设置方法.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 检测信息的正确性以及完整性
     * Chater.selfValidate()<BR>
     * <P>Author : zhouyanxin </P>
     * <P>Date : 2015年6月21日 </P>
     * @return
     */
    public boolean selfValidate() {
        return true;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
