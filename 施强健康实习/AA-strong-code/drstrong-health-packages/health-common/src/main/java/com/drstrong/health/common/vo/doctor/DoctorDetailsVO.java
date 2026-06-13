package com.drstrong.health.common.vo.doctor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(description = "医生详情")
public class DoctorDetailsVO {

    @ApiModelProperty(value = "医生Id")
    private Long doctorId;

    @ApiModelProperty(value = "医生用户中心Id")
    private Long ucUserId;

    @ApiModelProperty(value = "基本资料")
    private DoctorBaseInfoVO baseInfo;

    @ApiModelProperty(value = "资质信息")
    private DoctorLicenceVO licences;

    @ApiModelProperty(value = "银行卡信息")
    private List<BankCardVO> bankcards;

}
