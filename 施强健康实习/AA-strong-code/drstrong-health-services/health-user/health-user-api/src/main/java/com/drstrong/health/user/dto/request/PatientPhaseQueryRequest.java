package com.drstrong.health.user.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


/**
 * 分解患者id获取阶段信息
 * @author wuheng
 */
@Data
public class PatientPhaseQueryRequest implements Serializable {

    private static final long serialVersionUID = 4635711844211412885L;

    @ApiModelProperty("患者ucid")
    private List<Long> ucPatientIds;

    @ApiModelProperty("医生ucUserId")
    private List<Long> ucDoctorIds;

    @ApiModelProperty("项目id")
    private Long projectId;

    @ApiModelProperty("患者临观组id-activity_project_patient_group 表的id")
    private Long observationGroupId;

    @ApiModelProperty("量表接收人AccountTypeEnum 1 患者  2 医生")
    private Integer fillInType;


}
