package com.drstrong.health.common.request.bd;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author liuyi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PatientCommonHandleReq {

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("患者ucUserId")
    private Long patientUcUserId;

    @ApiModelProperty("扫码时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date scanTime;

    @ApiModelProperty("来源")
    private Integer source;

    @ApiModelProperty("医生ucid")
    private Long doctorUcId;

    @ApiModelProperty("治疗方案编号")
    private String prescriptionSn;

    @ApiModelProperty("陪诊记录id")
    private Long accompanyPatientsRecordId;

    @ApiModelProperty("是否发送预约单")
    private Boolean sendAppointment = true;
}
