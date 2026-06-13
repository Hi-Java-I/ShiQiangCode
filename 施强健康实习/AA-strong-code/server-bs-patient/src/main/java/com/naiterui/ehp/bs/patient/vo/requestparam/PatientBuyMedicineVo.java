package com.naiterui.ehp.bs.patient.vo.requestparam;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 患者处方够药咨询管理

 * @version 2016年4月20日 上午11:24:10 by linhf
 */
@ApiModel(description = "患者处方够药咨询管理")
public class PatientBuyMedicineVo implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -3413297263950627148L;
    /**
     * 唯一标识
     */
    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    /**
     * 密钥（命名选择是为了区分b2c接口密钥sign）
     */
    @ApiModelProperty(value = "密钥（命名选择是为了区分b2c接口密钥sign）")
    private String unionKey = "Serwkfjrewkjvlwe3483ddf";

    /**
     * 咨询申请状态：1,2-待处理，4-申请已通过
     */
    @ApiModelProperty(value = "咨询申请状态：1,2-待处理，4-申请已通过")
    private Integer status;

    public Long getPatientId() {
        return this.patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getUnionKey() {
        return this.unionKey;
    }

    public void setUnionKey(String unionKey) {
        this.unionKey = unionKey;
    }

    public Integer getStatus() {
        return this.status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "PatientBuyMedicineVo{" + "patientId=" + this.patientId + ", unionKey='" + this.unionKey + '\'' + ", status=" + this.status + '}';
    }
}
