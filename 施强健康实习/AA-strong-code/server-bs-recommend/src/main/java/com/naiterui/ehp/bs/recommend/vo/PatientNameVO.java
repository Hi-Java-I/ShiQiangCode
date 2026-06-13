/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo;

import java.io.Serializable;

/**
 * 患者名VO
 * @author guoyongxiang
 * @since 2.2.0
 */
public class PatientNameVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -4252669659806666992L;

    /*
     * 患者ID
     */
    private Long id;
    /*
     * 患者姓名
     */
    private String name;
    /*
     * 患者昵称
     */
    private String nickname;
    /*
     * 患者备注名
     */
    private String remarkName;
    /**
     * 患者头像：<code>headUrl</code>
     */
    private String headUrl;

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
     * @return String 取得域 name 的方法。
     */
    public String getName() {
        return name;
    }

    /**
     * @param name 对域 name 的设置方法.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return String 取得域 nickname 的方法。
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * @param nickname 对域 nickname 的设置方法.
     */
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    /**
     * @return String 取得域 remarkName 的方法。
     */
    public String getRemarkName() {
        return remarkName;
    }

    /**
     * @param remarkName 对域 remarkName 的设置方法.
     */
    public void setRemarkName(String remarkName) {
        this.remarkName = remarkName;
    }

    /**
     * @return String 取得域 headUrl 的方法。
     */
    public String getHeadUrl() {
        return headUrl;
    }

    /**
     * @param headUrl 对域 headUrl 的设置方法.
     */
    public void setHeadUrl(String headUrl) {
        this.headUrl = headUrl;
    }

}
