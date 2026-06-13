package com.naiterui.ehp.bs.patient.prodocl;

/**
 * 档案图片
 * <P>File name : MCaseFileImg.java </P>
 * <P>Author : NTR.Amber </P>
 * <P>Date : 2015年9月10日 </P>
 */
public class MCaseFileImg {
    /**
     * 上传时间：<code>uploadTime</code>
     */
    private Long uploadTime;
    /**
     * 图片地址：<code>url</code>
     */
    private String imgUrl;

    /**
     * @return Long 取得域 uploadTime 的方法。
     */
    public Long getUploadTime() {
        return this.uploadTime;
    }

    /**
     * @param uploadTime 对域 uploadTime 的设置方法.
     */
    public void setUploadTime(Long uploadTime) {
        this.uploadTime = uploadTime;
    }

    /**
     * @return String 取得域 url 的方法。
     */
    public String getImgUrl() {
        return this.imgUrl;
    }

    /**
     * @param url 对域 url 的设置方法.
     */
    public void setImgUrl(String url) {
        this.imgUrl = url;
    }

}
