package com.naiterui.ehp.bs.recommend.vo;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bp.utils.date.DateUtil;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 作废病历返回VO
 * @author gongbaoqiang
 * @date 2018/10/23 21:20
 * @since 3.4.0
 */
@ApiModel(value = "作废病历返回VO")
public class RecomInvalidVO implements Serializable {
    private static final long serialVersionUID = 439881824453809982L;
    @ApiModelProperty(value = "推荐ID")
    private Long recomId;

    @ApiModelProperty(value = "失效时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME)
    private Date invalidTime;

    public Long getRecomId() {
        return recomId;
    }

    public void setRecomId(Long recomId) {
        this.recomId = recomId;
    }

    public Date getInvalidTime() {
        return invalidTime;
    }

    public void setInvalidTime(Date invalidTime) {
        this.invalidTime = invalidTime;
    }
}
