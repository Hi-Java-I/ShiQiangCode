package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

import com.google.common.base.MoreObjects;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "BannerVO", description = "医生APP端首页数据接")
public class BannerVO implements Serializable {

    public static final int IS_READ_N = 0;
    public static final int IS_READ_Y = 1;

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 544874173469476182L;

    /**
     * banner图片url：<code>imageUrl</code>
     */
    @ApiModelProperty(value = "banner图片url")
    private String imageUrl;

    /**
     * banner跳转url：<code>targetUrl</code>
     */
    @ApiModelProperty(value = "banner跳转url")
    private String targetUrl;

    @ApiModelProperty(value = "版本编码")
    private String versionCode;
    // private int isRead;

    /**
     * @return String 取得域 imageUrl 的方法。
     */
    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * @param imageUrl 对域 imageUrl 的设置方法.
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /**
     * @return String 取得域 targetUrl 的方法。
     */
    public String getTargetUrl() {
        return targetUrl;
    }

    /**
     * @param targetUrl 对域 targetUrl 的设置方法.
     */
    public void setTargetUrl(String targetUrl) {
        this.targetUrl = targetUrl;
    }
    /*
    public int getIsRead() {
        return isRead;
    }
    
    public void setIsRead(int isRead) {
        this.isRead = isRead;
    }
    */

    public String getVersionCode() {
        return versionCode;
    }

    public void setVersionCode(String versionCode) {
        this.versionCode = versionCode;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("imageUrl", imageUrl).add("targetUrl", targetUrl).add("versionCode", versionCode).toString();
    }
}
