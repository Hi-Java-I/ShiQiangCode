package com.drstrong.health.user.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


/**
 *
 * @author wuheng
 */
@Data
public class PatientFollowConditionRequest implements Serializable {

    private static final long serialVersionUID = 4635711844211412885L;

    @ApiModelProperty("医生id")
    private List<Long> ucDoctorIds ;

    @ApiModelProperty("患者ucUserId")
    private List<Long> ucPatientIds;

    @ApiModelProperty("不良状态 0 良  1 不良")
    private Integer badFlag;

    @ApiModelProperty("随访状态 1 进行中  2 已完成")
    private Integer status;

    @ApiModelProperty("项目id")
    private Long projectId;

    @ApiModelProperty("患者临观组id-activity_project_patient_group 表的id")
    private Long observationGroupId;

    @ApiModelProperty("临观组activity_project_org_group 表的id")
    private Long activityGroupId;



}
