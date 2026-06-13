package com.drstrong.health.common.dto.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "添加处方实例关联关系DTO")
public class AddInstanceRelationDTO {

    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "处方实例id(处方实例表(dr_medication_recom)id)")
    private Long instanceId;

    @ApiModelProperty(value = "处方实例编号(处方实例表(dr_medication_recom)serial_number)")
    private String instanceSn;

    @ApiModelProperty(value = "处方实例类型 1:西医处方 2:中医处方 3:健康辅助方(暂不使用) 4:推荐处方")
    private Integer instanceType;

    @ApiModelProperty(value = "处方实例业务类型 0:普通方 1:协定方 2:常用方 3:健康辅助方(暂不使用) 4:推荐处方")
    private Integer instanceBusinessType;

    @ApiModelProperty(value = "处方编号")
    private String prescriptionSn;

    @ApiModelProperty(value = "关联父编号(处方实例无父子关系默认-1)")
    private String parentSn;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生uc_id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "患者uc_id")
    private Long ucPatientId;

    @ApiModelProperty(value = "修改状态 0：未修改  1：已修改")
    private Integer modifyState;

    @ApiModelProperty(value = "处方实例发送状态：0未发送 1已发送")
    private Integer sendState;

    @ApiModelProperty(value = "医生团队id")
    private Long doctorTeamId;

    @ApiModelProperty(value = "科室id")
    private Integer departmentId;

    @ApiModelProperty(value = "开放数量")
    private Integer instanceNum;

    @ApiModelProperty(value = "机构id")
    private Integer agencyId;
}
