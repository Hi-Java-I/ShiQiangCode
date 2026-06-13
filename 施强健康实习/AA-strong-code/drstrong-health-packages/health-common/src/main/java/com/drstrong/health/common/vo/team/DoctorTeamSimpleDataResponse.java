package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@ApiModel("医生团队数据-基本信息")
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorTeamSimpleDataResponse {

    @ApiModelProperty(value = "参考枚举类：com.drstrong.health.common.enums.DataTypeEnum 新枚举：102-问诊数 103-处方数 104-问卷收集数 107-案例分享数")
    private Integer dataType;

    @ApiModelProperty(value = "业务id")
    private String businessId;

    @ApiModelProperty(value = "业务状态")
    private Integer businessStatus;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者ucId")
    private Long ucPatientId;

}
