package com.naiterui.ehp.bs.emr.entity.mongo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.DiagnosisDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 线下病历
 *
 * @author lichaopi
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Document(collection = "patient_disease_pre")
public class PatientDiseasePre implements Serializable {

    private static final long serialVersionUID = -4036827667066088765L;

    @Id
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String id;

    @ApiModelProperty(value = "消息id")
    private String msgId;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生用户中心Id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "患者用户中心Id")
    private Long ucPatientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    @ApiModelProperty(value = "患者年龄单位")
    private String patientAgeUnit;

    @ApiModelProperty(value = "患者出生年月")
    private String patientBirth;

    @ApiModelProperty(value = "患者性别，0:女，1:男，2:未知")
    private Integer patientGender;

    @ApiModelProperty(value = "诊断列表")
    private List<DiagnosisDTO> diagnosisList;

    @ApiModelProperty(value = "就诊时间")
    private String inquiryTime;

    private PatientDisease.PrescriptionInfo prescriptionInfo;

    @ApiModelProperty(value = "病情描述")
    private String description;

    @ApiModelProperty(value = "病历图片")
    private List<String> imgUrls;

    @ApiModelProperty(value = "病历图片文件")
    private List<PatientDisease.FileVO> imgUrlList;

    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    private Date createAt;

    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    private String createBy;

    @ApiModelProperty("创建人id")
    private Long createId;

    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    private Date changeAt;

    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    private String changeBy;

    /**
     * @see com.naiterui.ehp.bs.emr.enums.NoMedicationEnum
     * <p>
     * 暂无用药 1-是 0-否
     */
    private Integer noMedication;

    /**
     * 预病历是否整理 1-是 0-否
     */
    private Integer dealFlag;

}
