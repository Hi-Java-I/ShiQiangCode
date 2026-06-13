/**
 *
 */
package com.naiterui.ehp.bs.recommend.vo;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 推荐医生备案信息
 * @since 2.16
 */
@ApiModel(value = "推荐医生备案信息VO")
public class RecomRecordVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -697239357585912670L;
    @ApiModelProperty(value = "是否禁止推药，0:历史数据-阻断发送， 1：允许，2：禁止，3：非提醒备案-继续发送")
    private Integer forbidenRecom;
    @ApiModelProperty(value = "提示信息")
    private String remindInfo;

    public Integer getForbidenRecom() {
        return forbidenRecom;
    }

    public void setForbidenRecom(Integer forbidenRecom) {
        this.forbidenRecom = forbidenRecom;
    }

    public String getRemindInfo() {
        return remindInfo;
    }

    public void setRemindInfo(String remindInfo) {
        this.remindInfo = remindInfo;
    }


    @Override
    public String toString() {
        return "RecomRecordVO [forbidenRecom=" + forbidenRecom + ", remindInfo=" + remindInfo + "]";
    }

}
