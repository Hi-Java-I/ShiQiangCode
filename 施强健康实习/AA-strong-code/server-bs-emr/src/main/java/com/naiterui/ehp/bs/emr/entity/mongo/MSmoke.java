package com.naiterui.ehp.bs.emr.entity.mongo;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * 吸烟状况
 *

 * @since 2.16
 */
public class MSmoke implements Serializable {
    /**
     * 吸烟状态：0已戒烟
     */
    public static final int SMOKE_STATUS_QUIT = 0;
    /**
     * 吸烟状态：1吸烟
     */
    public static final int SMOKE_STATUS_YES = 1;
    /**
     * 吸烟状态：2不吸烟
     */
    public static final int SMOKE_STATUS_NO = 2;
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -374617555438426735L;
    /**
     * <日吸烟量>
     */
    private String perdayNum;
    /**
     * <开始吸烟年龄>
     */
    private String smokeStart;
    /**
     * 状态：0已戒烟1吸烟2不吸烟
     */
    private String status;

    public String getPerdayNum() {
        return this.perdayNum;
    }

    public void setPerdayNum(String perdayNum) {
        this.perdayNum = perdayNum;
    }

    public String getSmokeStart() {
        return this.smokeStart;
    }

    public void setSmokeStart(String smokeStart) {
        this.smokeStart = smokeStart;
    }

    public String getStatus() {
        return this.status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
