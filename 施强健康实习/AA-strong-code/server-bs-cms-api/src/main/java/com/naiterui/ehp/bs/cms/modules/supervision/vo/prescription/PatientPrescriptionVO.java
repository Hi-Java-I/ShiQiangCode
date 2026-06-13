/**
 *
 */
package com.naiterui.ehp.bs.cms.modules.supervision.vo.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 患者处方笺详情VO
 * @since 2.16
 */
@ApiModel(value = "PatientPrescriptionVO", description = "患者处方笺详情VO")
public class PatientPrescriptionVO extends PrescriptionDetailVO {
    @ApiModelProperty(value = "是否超过两小时求药有效期：0，否；1，是[PT-2.18.0新增]")
    private Integer canRequire;
    @ApiModelProperty(value = "医生咨询费价格(0:免费，1:收费)")
    private Integer chargeStatus;

    public Integer getCanRequire() {
        return canRequire;
    }

    public void setCanRequire(Integer canRequire) {
        this.canRequire = canRequire;
    }

    public Integer getChargeStatus() {
        return chargeStatus;
    }

    public void setChargeStatus(Integer chargeStatus) {
        this.chargeStatus = chargeStatus;
    }
}
