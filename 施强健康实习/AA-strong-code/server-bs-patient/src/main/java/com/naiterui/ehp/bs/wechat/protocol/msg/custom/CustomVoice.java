package com.naiterui.ehp.bs.wechat.protocol.msg.custom;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author zhoupeipei
 * @date 2019/3/4 下午3:06
 * @since 1.0.0
 */
public class CustomVoice implements Serializable {
    private static final long serialVersionUID = 5575211256120368072L;
    @JsonProperty("media_id")
    private String mediaId;

    public String getMediaId() {
        return mediaId;
    }

    public CustomVoice(String mediaId) {
        this.mediaId = mediaId;
    }

    public void setMediaId(String mediaId) {
        this.mediaId = mediaId;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
