package com.naiterui.ehp.bs.cms.modules.agency.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "互联网医院列表VO")
public class AgencyVO implements Serializable {
    private static final long serialVersionUID = 4562998320058872465L;
    private Long id;
    private String name;
    @ApiModelProperty(value = "已关联药房")
    private String relatedWarehouse;
    @ApiModelProperty(value = "已关联药店")
    private String relatedPharmacy;
    @ApiModelProperty(value = "备案医生数")
    private Long recordDoctorNum = 0L;
    @ApiModelProperty(value = "关联实体医院")
    private String physicalHospital;
    @ApiModelProperty(value = "关联实体医院地址")
    private String physicalHospitalAddress;

}
