package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 提现申请校验结果VO
 * @author YongYang
 * @since 1.0.0
 */
@ApiModel(value = "ApplyCashResultVO", description = "提现申请校验结果VO ")
public class ApplyCashResultVO implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -305976589996361823L;
    @ApiModelProperty(value = "提现（1：允许，2：禁止，0：无文案（历史数据））")
    private Integer withdrawal;
    @ApiModelProperty(value = "提醒文案")
    private String remindInfo;

    public Integer getWithdrawal() {
        return withdrawal;
    }

    public void setWithdrawal(Integer withdrawal) {
        this.withdrawal = withdrawal;
    }

    public String getRemindInfo() {
        return remindInfo;
    }

    public void setRemindInfo(String remindInfo) {
        this.remindInfo = remindInfo;
    }

    @Override
    public String toString() {
        return "ApplyCashResultVO [withdrawal=" + withdrawal + ", remindInfo=" + remindInfo + "]";
    }

}
