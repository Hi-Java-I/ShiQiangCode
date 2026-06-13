package com.naiterui.ehp.bs.emr.vo.scale;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 医生填写量表VO
 *
 * @author yingsu
 * @date 2018/11/15 15:38
 * @since 1.0.0
 */
@ApiModel(value = "DoctorScaleVO", description = "医生填写量表VO")
public class DoctorScaleVO implements Serializable {
    private static final long serialVersionUID = 3526694212020245167L;

    @ApiModelProperty(value = "量表编号")
    private String extBizId;

    public DoctorScaleVO() {
    }

    public DoctorScaleVO(String extBizId) {
        this.extBizId = extBizId;
    }

    public String getExtBizId() {
        return this.extBizId;
    }

    public void setExtBizId(String extBizId) {
        this.extBizId = extBizId;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
