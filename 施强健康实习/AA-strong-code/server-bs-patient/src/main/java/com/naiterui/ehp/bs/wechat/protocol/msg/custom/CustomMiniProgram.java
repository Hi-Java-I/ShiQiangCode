package com.naiterui.ehp.bs.wechat.protocol.msg.custom;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author zhoupeipei
 * @date 2019/2/19 下午2:19
 * @since 1.0.0
 */
public class CustomMiniProgram implements Serializable {
    private static final long serialVersionUID = 8535735380277153818L;
    /**
     * 卡片标题
     */
    private String title;
    /**
     * 小程序appid
     */
    @JsonProperty("appid")
    private String appId;
    /**
     * 目标路径
     */
    @JsonProperty("pagepath")
    private String pagePath;
    /**
     * 媒体文件id
     */
    @JsonProperty("thumb_media_id")
    private String thumbMediaId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getPagePath() {
        return pagePath;
    }

    public void setPagePath(String pagePath) {
        this.pagePath = pagePath;
    }

    public String getThumbMediaId() {
        return thumbMediaId;
    }

    public void setThumbMediaId(String thumbMediaId) {
        this.thumbMediaId = thumbMediaId;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
