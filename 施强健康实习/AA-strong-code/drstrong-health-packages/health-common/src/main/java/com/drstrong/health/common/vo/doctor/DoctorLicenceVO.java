package com.drstrong.health.common.vo.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DoctorLicenceVO {


    /**
     * 医生主键
     */
    private Long doctorId;

    /**
     *  用户中心用户id
     */
    private Long ucUserId;

    /**
     * 身份证
     */
    @ApiModelProperty(value = "身份证")
    private LicenceVO idCard;

    /**
     * 职称证书
     */
    @ApiModelProperty(value = "职称证书")
    private LicenceVO titleCertificate;

    /**
     * 医师资格证
     */
    @ApiModelProperty(value = "医师资格证")
    private LicenceVO qualificationCertificate;
}
