package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 群发group信息
 */
@ApiModel("群发消息")
@Data
public class MassGroupInfoVO implements Serializable {
    private static final long serialVersionUID = 2166112546023674227L;
    @ApiModelProperty("群组ID")
    private String groupId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("医生名字")
    private String doctorName;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("患者名字")
    private String patientName;

    @ApiModelProperty("医患id组合：医生-患者")
    private String combineId;

    @ApiModelProperty("医患组合名：医生-患者")
    private String combineName;

    public String getCombineId() {
        return String.format("%d-%d", ucDoctorId, ucPatientId);
    }

    public String getCombineName() {
        return String.format("%s-%s", doctorName, patientName);
    }
}
