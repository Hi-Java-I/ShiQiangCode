package com.drstrong.health.common.dto.cooperationhospital;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 合作医院配置信息
 * @author wuheng
 */
@Data
public class CooperationHospitalInfoDTO implements Serializable {

    private static final long serialVersionUID = 1454283609133323956L;

    @ApiModelProperty("合作医院名称")
    private String hospitalName;

    @ApiModelProperty("合作医院科室名称")
    private String departmentName;

    @ApiModelProperty("合作医院医生名称")
    private String doctorName;

    @ApiModelProperty("合作医院logo")
    private String hospitalLogo;


}
