package com.naiterui.ehp.bs.recommend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 用药安全提醒VO
 * @Description

 * @version 2017年7月21日 by wangchuan
 */
@ApiModel(value = "RecomRemindVO", description = "用药安全提醒VO")
public class RecomRemindVO {
    /** 是否提示：0.不提示 1.提示 */
    @ApiModelProperty(value = "是否提示：0.不提示 1.提示")
    private Integer remind;

    /** 提醒内容 */
    @ApiModelProperty(value = "提醒内容")
    private String content;

    public static final Integer REMIND_FALSE = 0;
    public static final Integer REMIND_TRUE = 1;

    public Integer getRemind() {
        return remind;
    }

    public void setRemind(Integer remind) {
        this.remind = remind;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

}
