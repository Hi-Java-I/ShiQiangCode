package com.drstrong.health.common.dto.patient;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 医院患者病历信息
 * @author wuheng
 */
@Data
@ApiModel(description = "医院患者病历信息")
public class PatientPersionDoctorHisContentDTO {
    @ApiModelProperty(value = "PID")
    private String pid;
    @ApiModelProperty(value = "主诉")
    private String chiefComplaint;
    @ApiModelProperty(value = "现病史")
    private String currentMedicalHistory;
    @ApiModelProperty(value = "体格检查")
    private String physiqueInspect;
    @ApiModelProperty(value = "辅助检查")
    private String assistantInspect;
    @ApiModelProperty(value = "处理")
    private String handle;
    @ApiModelProperty(value = "补充说明")
    private String supplementDescribe;
    @ApiModelProperty(value = "诊断名称")
    private String diagnosisName;
    @ApiModelProperty(value = "就诊科室")
    private String medicalDepartment;
    @ApiModelProperty(value = "书写医生")
    private String writingoctor;
    @ApiModelProperty(value = "就诊日期")
    private String medicalDate;
    @ApiModelProperty(value = "既往史")
    private String pastHistory;
    @ApiModelProperty(value = "个人史")
    private String personHistory;
    @ApiModelProperty(value = "家族史")
    private String familyHistory;
    @ApiModelProperty(value = "门诊电子病历ID，唯一号")
    private String medicalRecordId;
    @ApiModelProperty(value = "门诊流水号")
    private String outPatientNo;
}
