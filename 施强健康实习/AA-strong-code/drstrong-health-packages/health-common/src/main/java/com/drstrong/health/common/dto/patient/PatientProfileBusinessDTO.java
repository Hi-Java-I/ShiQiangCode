package com.drstrong.health.common.dto.patient;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

@Data
@Accessors(chain = true)
@ApiModel("获取业务就诊人请求体")
public class PatientProfileBusinessDTO {

    public static final int SORT_TYPE_DEFAULT = 0;
    public static final int SORT_TYPE_ALL = 1;
    public static final int SORT_TYPE_SELF = 2;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("患者账号ucId")
//    @NotNull(message = "所属患者账号ucID不能为空")
    private Long ucPatientId;

    @ApiModelProperty("医生账号ucID")
    @NotNull(message = "医生账号ID不能为空")
    private Long ucDoctorId;

    @ApiModelProperty("取值排序类型： 0-默认场景 先问诊 再预约单 最后本人  1-先问诊中(不区分状态) 再问诊结束 最后主账号 2-取本人")
    private Integer sortType = 0;
}