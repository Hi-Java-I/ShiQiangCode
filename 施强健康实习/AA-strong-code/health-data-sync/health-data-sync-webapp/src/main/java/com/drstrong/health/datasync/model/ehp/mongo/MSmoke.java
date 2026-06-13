package com.drstrong.health.datasync.model.ehp.mongo;

import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;

@Data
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

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
