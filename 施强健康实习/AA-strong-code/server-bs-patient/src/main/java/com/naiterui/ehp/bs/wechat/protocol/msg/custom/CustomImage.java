package com.naiterui.ehp.bs.wechat.protocol.msg.custom;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author zhoupeipei
 * @date 2019/3/4 下午3:09
 * @since 1.0.0
 */
public class CustomImage implements Serializable {
    private static final long serialVersionUID = -8660948070176742979L;
    @JsonProperty("media_id")
    private String mediaId;

    public CustomImage(String mediaId) {
        this.mediaId = mediaId;
    }

    public String getMediaId() {
        return mediaId;
    }

    public void setMediaId(String mediaId) {
        this.mediaId = mediaId;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
