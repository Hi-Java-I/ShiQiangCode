package com.naiterui.ehp.bs.emr.vo.healtharchives;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.emr.vo.DiagnosisRecomVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zkp
 */
@ApiModel(value = "MedicalRecordsVO", description = "线上病历 VO")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OnlineCaseVO implements Serializable {

    @ApiModelProperty(value = "记录id")
    private String id;

    @ApiModelProperty(value = "互联网医院Id")
    private Integer agencyId;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "医生职称")
    private String title;

    @ApiModelProperty(value = "科室")
    private String department;

    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty(value = "就诊人id")
    private Long patientProfileId;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "患者姓名")
    private String name;

    @ApiModelProperty(value = "患者性别0女1男")
    private Integer gender;

    @ApiModelProperty(value = "年龄")
    private String age;

    @ApiModelProperty(value = "年龄单位:岁，月，周")
    private String ageUnit;

    @ApiModelProperty(value = "诊断 （，分隔）")
    private String diagnosisNames;

    @ApiModelProperty(value = "主诉")
    private String mainComplaint;

    @ApiModelProperty(value = "1-中医 0-西医")
    private Integer chineseMedicine;

    @ApiModelProperty(value = "处方id" )
    private Long prescriptionId;

    @ApiModelProperty(value = "处方笺编号" )
    private String prescriptionNumber;

    @ApiModelProperty(value = "处方笺备注" )
    private String remark;

    @ApiModelProperty(value = "处方名称" )
    private String prescriptionName;

    @ApiModelProperty(value = "1:协定方 2:常用方 3:健康辅助方(暂不使用) 4:推荐处方")
    private Integer instanceBusinessType;

    @ApiModelProperty(value = "处方实例数量")
    private Integer instanceNum;

    @ApiModelProperty(value = "处方药品" )
    private String prescriptionDrug;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @ApiModelProperty(value = "创建时间（yyyy-MM-dd hh:mm）")
    private Date createAt;

    @ApiModelProperty(value = "病历类型 4-普通病历 7-带处方病历")
    private Integer caseType;

    @ApiModelProperty(value = "病历诊断列表【包含备注信息】")
    private List<DiagnosisRecomVO> diagnosisInfoList;

    @ApiModelProperty(value = "西医诊断")
    private List<DiagnosisRecomVO> westernDiagnosis;

    @ApiModelProperty(value = "联合处方父编号")
    private String unionPreParentSn;

    @ApiModelProperty(value = "所有诊断的名称，使用特定符号拼接")
    private String diagnosisStr;

    public List<String> getAllDiagnosisName() {
        if (CollectionUtil.isEmpty(diagnosisInfoList)) {
            diagnosisInfoList = Lists.newArrayList();
        }
        if (CollectionUtil.isEmpty(westernDiagnosis)) {
            westernDiagnosis = Lists.newArrayList();
        }
        diagnosisInfoList.addAll(westernDiagnosis);
        diagnosisInfoList = diagnosisInfoList.stream()
                .filter(diagnosis -> diagnosis.getDiagnosisId() != null && diagnosis.getDiagnosisType() != null && diagnosis.getDiagnosisType() == 1) // 过滤掉空值
                .collect(Collectors.toMap(
                        diagnosis -> diagnosis.getDiagnosisId() + StrUtil.C_UNDERLINE + diagnosis.getDiagnosisType(),
                        diagnosis -> diagnosis, (existing, replacement) -> existing
                )).values().stream().collect(Collectors.toList());
        return diagnosisInfoList.stream().map(DiagnosisRecomVO::getDiagnosisName).filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }

    @ApiModelProperty(value = "中医证型")
    private List<DiagnosisRecomVO> chineseDiagnosis;
}
