/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo.certification;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 医生证书凭证VO
 * @author Ldl 
 * @since 1.0.0
 */
@ApiModel(value = "医生证书凭证申请返回结构", description = "医生证书凭证申请返回结构")
public class DoctorCertificateVoucherVO {

    @ApiModelProperty(value = "凭证号")
    private String voucherId;// 凭证ID
    @ApiModelProperty(value = "身份证号")
    private String idCardNum;// 身份证号

    public String getVoucherId() {
        return voucherId;
    }

    public void setVoucherId(String voucherId) {
        this.voucherId = voucherId;
    }

    public String getIdCardNum() {
        return idCardNum;
    }

    public void setIdCardNum(String idCardNum) {
        this.idCardNum = idCardNum;
    }

}
