package com.naiterui.ehp.bs.cms.modules.doctorLabel.dto;

import com.drstrong.health.mybatis.crypt.EncryptField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/1/14
 */
@Data
public class DoctorInfoDTO {

    @ApiModelProperty(value = "医生茴茴Id")
    private Long doctorId;

    @ApiModelProperty(value = "医生用户中心Id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @EncryptField
    @ApiModelProperty(value = "医生手机号")
    private String doctorPhone;

    @ApiModelProperty(value = "线下执业医院")
    private String hospitalName;

    @ApiModelProperty(value = "bdErpId")
    private String erpId;

}

