package com.drstrong.health.common.dto.patient;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Data
@Accessors(chain = true)
@ApiModel("患者就诊人列表-批量")
public class PatientProfileListCommonDTO {

    @ApiModelProperty("患者账号ID")
    private List<Long> ucPatientIds;

    @ApiModelProperty("就诊人IDs")
    private List<Long> patientProfileIds;

    @ApiModelProperty("状态：0-正常 1-禁用删除  不传时不区分禁用状态")
    private Integer profileStatus;

    @ApiModelProperty("关系：0-本人 1-父母 3-爱人 4-子女 5-亲戚朋友 6-其他 com.drstrong.health.common.enums.PatientProfileRelationTypeEnum")
    private Integer relation;

    @ApiModelProperty("查询数量")
    private Integer limit = 2000;

    /**
     * 重写set方法
     */
    public PatientProfileListCommonDTO setUcPatientIds(List<Long> ucPatientIds) {
        if (ucPatientIds != null) {
            ucPatientIds = ucPatientIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        }
        this.ucPatientIds = ucPatientIds;
        return this;
    }

    public PatientProfileListCommonDTO setPatientProfileIds(List<Long> patientProfileIds) {
        if (patientProfileIds != null) {
            patientProfileIds = patientProfileIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        }
        this.patientProfileIds = patientProfileIds;
        return this;
    }

}