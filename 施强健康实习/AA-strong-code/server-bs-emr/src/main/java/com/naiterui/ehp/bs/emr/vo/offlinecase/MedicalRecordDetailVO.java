package com.naiterui.ehp.bs.emr.vo.offlinecase;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class MedicalRecordDetailVO {
    @ApiModelProperty(value = "就诊时间")
    private String medicalDate;
    @ApiModelProperty(value = "就诊科室")
    private String medicalDepartment;
    @ApiModelProperty(value = "接诊医生")
    private String writingDoctor;
    @ApiModelProperty(value = "主诉")
    private String chiefComplaint;
    @ApiModelProperty(value = "现病史")
    private String currentMedicalHistory;
    @ApiModelProperty(value = "既往史")
    private String pastHistory;
    @ApiModelProperty(value = "个人史")
    private String personHistory;
    @ApiModelProperty(value = "家族史")
    private String familyHistory;
    @ApiModelProperty(value = "体格检查")
    private String physiqueInspect;
    @ApiModelProperty(value = "辅助检查")
    private String assistantInspect;
    @ApiModelProperty(value = "诊断")
    private String diagnosisName;
    @ApiModelProperty(value = "处理")
    private String handle;
    @ApiModelProperty(value = "患者ucID")
    private Long ucPatientId;
}
