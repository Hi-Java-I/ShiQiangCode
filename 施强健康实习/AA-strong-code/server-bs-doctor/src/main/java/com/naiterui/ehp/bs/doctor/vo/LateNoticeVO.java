package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 最近一条公告或通知
 *
 * @author lichaopi
 * @since 1.0.0
 */
@ApiModel(value = "LateNoticeVO", description = "最近一条公告或通知")
public class LateNoticeVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;

    /**
     * 行业新闻
     */
    //public static final long NOTICETYPE_NEW = 1;
    /** 医生学院 */
    //public static final long NOTICETYPE_DOCTOR = 2;
    /**
     * 系统公告
     */
    public static final long NOTICETYPE_SYSTEM = 3;
    /**
     * 系统通知
     */
    public static final long NOTICETYPE_DYNAMIC = 4;

    @ApiModelProperty(value = "类型：1：行业新闻，2：医生学院，3：系统公告，4：系统通知")
    private Long noticeType;

    @ApiModelProperty(value = "最近一条标题内容")
    private String title;

    @ApiModelProperty(value = "跳转页面")
    private String linkUrl;

    @ApiModelProperty(value = "发送时间(时间戳)")
    private Long sendTime;

    public Long getNoticeType() {
        return noticeType;
    }

    public void setNoticeType(Long noticeType) {
        this.noticeType = noticeType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    public Long getSendTime() {
        return sendTime;
    }

    public void setSendTime(Long sendTime) {
        this.sendTime = sendTime;
    }

}
