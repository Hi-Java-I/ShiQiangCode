package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

/**
 * 首页banner分享相关信息
 * @author fangguanhong
 * @since 1.0.0
 */
public class BannerShareVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1991857681204441108L;

    /** 是否可分享：否 */
    public static final Integer SHARE_N = 0;
    /** 是否可分享：是 */
    public static final Integer SHARE_Y = 1;

    /**
     * banner标题：<code>title</code>
     */
    private String title;

    /**
     * 是否可分享(0,否;1,是)：<code>flag</code>
     */
    private Integer flag;

    public BannerShareVO(String title, Integer flag) {
        this.title = title;
        this.flag = flag;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getFlag() {
        return flag;
    }

    public void setFlag(Integer flag) {
        this.flag = flag;
    }
}
