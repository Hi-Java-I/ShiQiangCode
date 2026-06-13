package com.drstrong.health.user.vo.activity;

import com.drstrong.health.user.dto.PatientFollowPhaseDetailDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @ClassName ActivityProjectPatientInfoVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/15 19:20
 */
@Data
public class ActivityProjectPatientInfoVO {
    /**
     * 医生ucId
     */
    private Long ucDoctorId;
    /**
     * 医生Id
     */
    private Long doctorId;
    /**
     * 医生名称
     */
    private String doctorName;
    /**
     * 患者ucId
     */
    private Long ucPatientId;
    /**
     * 患者Id
     */
    private Long patientId;
    /**
     * 患者名称
     */
    private String patientName;
    /**
     * 患者性别
     */
    private Integer gender;
    /**
     * 患者年龄
     */
    private Integer age;
    /**
     * 患者头像
     */
    private String headUrl;
    /**
     * 组id
     */
    private Long observationGroupId;
    /**
     * 项目id
     */
    private Long projectId;
    /**
     * 项目code
     */
    private String projectCode;
    /**
     * 入组规则等信息
     */
    private String detail;
    /**
     * 入组表id
     */
    private Long observationId;

    /**
     * 随访信息
     */
    private List<PatientFollowPhaseDetailDTO> patientFollowPhaseDetailDTOS;
    /**
     * 随访信息
     */
    private List<PatientFollowPhaseDetailDTO> doctorFollowPhaseDetailDTOS;
}
