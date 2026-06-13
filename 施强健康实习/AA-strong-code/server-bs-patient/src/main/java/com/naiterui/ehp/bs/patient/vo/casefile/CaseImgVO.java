package com.naiterui.ehp.bs.patient.vo.casefile;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * 病例图片信息VO。患者端、医生端、CMS通用。根据需求选择需要的字段信息。
 * <P>File name : CaseImgVO.java </P>
 * <P>Author : NTR.Amber </P>
 * <P>Date : 2015年9月13日 </P>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CaseImgVO {
    /**
     * 上传时间：<code>uploadTime</code>
     */
    @JsonInclude(Include.NON_NULL)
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
     * @return String 取得域 imgUrl 的方法。
     */
    public String getImgUrl() {
        return this.imgUrl;
    }

    /**
     * @param imgUrl 对域 imgUrl 的设置方法.
     */
    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }

}
