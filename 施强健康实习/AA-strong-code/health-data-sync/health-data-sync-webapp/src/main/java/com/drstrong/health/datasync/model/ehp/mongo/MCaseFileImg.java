package com.drstrong.health.datasync.model.ehp.mongo;

import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;


@SuppressWarnings("unused")
@Data
public class MCaseFileImg implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 4478299554629772854L;
    /**
     * 上传时间：<code>uploadTime</code>
     */
    private Long uploadTime;
    /**
     * 图片地址：<code>url</code>
     */
    private String imgUrl;

    public MCaseFileImg() {

    }

    public MCaseFileImg(Long uploadTime, String imgUrl) {
        this.uploadTime = uploadTime;
        this.imgUrl = imgUrl;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
