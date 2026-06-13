package com.drstrong.health.common.dto.cure;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/12/20 15:06
 */
@Data
@ApiModel(description = "医院患者信息")
public class HospitalPatientInfoDTO {
    @ApiModelProperty(value = "PID")
    private String pid;
    @ApiModelProperty(value = "性别")
    private String sex;
    @ApiModelProperty(value = "性别名称")
    private String sexName;
    @ApiModelProperty(value = "年龄")
    private String age;
    @ApiModelProperty(value = "出生日期")
    private String birthDate;
    @ApiModelProperty(value = "身份证号")
    private String identificationNumber;
    @ApiModelProperty(value = "病人姓名")
    private String patientName;
    @ApiModelProperty(value = "地址")
    private String address;
    @ApiModelProperty(value = "联系电话")
    private String phone;
    @ApiModelProperty(value = "病案号")
    private String medicalRecordNumber;
}
