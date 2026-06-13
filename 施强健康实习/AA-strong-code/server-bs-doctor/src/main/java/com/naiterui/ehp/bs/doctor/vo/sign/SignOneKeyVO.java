/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo.sign;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 一键签到VO
 * @author guoyongxiang
 * @since 1.0.0
 */
@ApiModel("OneKeySignVO")
public class SignOneKeyVO {

    @ApiModelProperty(value = "签到积分")
    /** 签到获得积分 */
    private Integer signPoint;

    public SignOneKeyVO() {
        super();
    }

    public SignOneKeyVO(Integer signPoint) {
        super();
        this.signPoint = signPoint;
    }

    public Integer getSignPoint() {
        return signPoint;
    }

    public void setSignPoint(Integer signPoint) {
        this.signPoint = signPoint;
    }

}
