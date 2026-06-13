package com.naiterui.ehp.bs.doctor.vo.licence;

import java.io.Serializable;

import io.swagger.annotations.ApiModelProperty;

/**
 * 备案返回结果
 * @author YongYang
 * @since 1.0.0
 */
public class RecordResultVo implements Serializable{

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -3889029147808307863L;
    /**
     * 是否为广东
     */
    @ApiModelProperty(value = "是否为广东省医生（0：否，1：是）")
    private Integer flag;
    @ApiModelProperty(value = "提醒信息")
    private String remindInfo;

    public Integer getFlag() {
        return flag;
    }

    public void setFlag(Integer flag) {
        this.flag = flag;
    }

    public String getRemindInfo() {
        return remindInfo;
    }

    public void setRemindInfo(String remindInfo) {
        this.remindInfo = remindInfo;
    }

}
