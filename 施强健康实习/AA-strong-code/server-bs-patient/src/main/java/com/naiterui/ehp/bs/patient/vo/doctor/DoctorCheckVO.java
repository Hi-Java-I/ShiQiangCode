package com.naiterui.ehp.bs.patient.vo.doctor;

import java.io.Serializable;

import com.google.common.base.MoreObjects;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 患者上级医生和私人医生校验VO

 * @since 2.24
 */
@ApiModel(value = "DoctorCheckVO", description = "患者上级医生和私人医生校验VO")
public class DoctorCheckVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1010460224752243677L;
    @ApiModelProperty(value = "是否有上级医生")
    private boolean hasRecom;
    @ApiModelProperty(value = "是否有私人医生")
    private boolean hasPersonal;

    public boolean isHasRecom() {
        return hasRecom;
    }

    public boolean isHasPersonal() {
        return hasPersonal;
    }

    public void setHasRecom(boolean hasRecom) {
        this.hasRecom = hasRecom;
    }

    public void setHasPersonal(boolean hasPersonal) {
        this.hasPersonal = hasPersonal;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("hasRecom", hasRecom).add("hasPersonal", hasPersonal).toString();
    }
}
