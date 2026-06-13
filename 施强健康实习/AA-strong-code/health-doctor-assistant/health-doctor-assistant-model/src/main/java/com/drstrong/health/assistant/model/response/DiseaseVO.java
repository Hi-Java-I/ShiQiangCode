package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author liping
 * @since 2022/6/6
 */
@Data
public class DiseaseVO implements Serializable {

    private static final long serialVersionUID = -6797936333943678953L;

    @ApiModelProperty(value = "id")
    private String id;
    @ApiModelProperty(value = "患者ID")
    private Long patientId;
    @ApiModelProperty(value = "患者姓名")
    private String patientName;
    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;
    @ApiModelProperty(value = "患者年龄单位")
    private String patientAgeUnit;
    @ApiModelProperty(value = "患者性别，0:女，1:男，2:未知")
    private Integer patientGender;
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;
    @ApiModelProperty(value = "科室ID")
    private Long departmentId;
    @ApiModelProperty(value = "科室名称")
    private String offlineDepartment;
    @ApiModelProperty(value = "就诊诊断")
    private String offlineDiagnosis;
    @ApiModelProperty(value = "病情描述")
    private String description;
    @ApiModelProperty(value = "就诊日期")
    private String inquiryTime;
    @ApiModelProperty(value = "线下病历图片")
    private List<String> imgUrls;
    @ApiModelProperty(value = "患者用户中心Id")
    private Long ucPatientId;
    @ApiModelProperty(value = "医生用户中心Id")
    private Long ucDoctorId;
    @ApiModelProperty(value = "创建时间")
    private Date createAt;
    @ApiModelProperty(value = "创建人id")
    private String createBy;
    @ApiModelProperty(value = "创建人姓名")
    private String createName;
    @ApiModelProperty(value = "群组id")
    private String groupId;

    @ApiModelProperty(value = "上传人类型")
    private Integer uploaderType;

    @ApiModelProperty(value = "处方药品")
    private List<String> medicationNames;

    @ApiModelProperty(value = "患者权限 1-有，0-无")
    private Integer patientPermission;

}
