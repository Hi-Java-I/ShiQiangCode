package com.naiterui.ehp.bs.recommend.vo.activity;

import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@Data
public class PatientInfoVO {

    @ApiModelProperty(value = "患者id")
    private Long id;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "患者性别:0.女 1.男")
    private Integer gender;

    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    @ApiModelProperty(value = "患者年龄单位")
    private String patientAgeUnit;

    @ApiModelProperty(value = "患者诊断")
    private List<Diagnosis> diagnoses;

}
