package com.naiterui.ehp.bs.emr.vo.healtharchives.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.emr.vo.DiagnosisRecomVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 *线下处方参数
 */
@Accessors(chain = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PresOfflineSubmitDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 处方笺编号
     */
    private String serialNumber;


    /**
     * 患者id
     */
    @ApiModelProperty(value = "患者id",required = true)
    @NotNull(message = "患者ID不能为空")
    private Long patientId;

    /**
     * 患者名称
     */
    @ApiModelProperty(value = "患者名称",required = true)
    @NotEmpty(message = "患者姓名不能为空")
    private String patientName;

    /**
     * 活动模板id
     */
    @ApiModelProperty(value = "活动模板id",required = true)
    @NotNull(message = "活动模板id不能为空")
    private Long activityTemplateId;

    /**
     * 诊断id
     */
    @ApiModelProperty(value = "诊断id",required = true)
    @NotNull(message = "诊断id不能为空")
    private List<Long> diagnosisIds;


    /**
     * 诊断id
     */
    @ApiModelProperty(value = "诊断信息",required = true)
    private List<DiagnosisRecomVO> diagnosisInfoList;


    /**
     * 处方药品spuIds列表
     */
    @ApiModelProperty(value = "处方药品spuIds列表",required = true)
    @Size(min = 1, message = "处方图片列表不能为空")
    private List<Long> spuIds;

    /**
     * 购药时间
     */
    @ApiModelProperty(value = "购药时间",required = true)
    @NotNull(message = "购药时间不能为空")
    @JsonFormat(pattern= "yyyy-MM-dd",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date purchaseTime;

    /**
     * 用药周期 1-90天
     */
    @ApiModelProperty(value = "用药周期 1-90天",required = true)
    @NotNull(message = "用药周期不能为空")
    @Max(value = 90, message = "用药周期不能超过90天")
    @Min(value = 1, message = "用药周期不能小于1天")
    private Integer medicineCycle;

    /**
     * 处方图片列表
     */
    @ApiModelProperty(value = "处方图片列表",required = true)
    @Size(min = 1, message = "处方图片列表不能为空")
    private List<String> prescriptionPicUrls;

    /**
     * 检查单图片列表
     */
    @ApiModelProperty(value = "检查单图片列表",required = true)
    private List<String> checklistUrls;

    /**
     * 活动模板id
     */
    @ApiModelProperty(value = "活动模板名称， 前端不需要传， 传了也不用",required = false)
    private String activityTemplateName;


    private Long ucDoctorId;

    private Long ucPatientId;

    private Long doctorId;

    private String doctorName;

    private Long departmentId;

    /**
     * 线下病历id
     */
    private String offlineCaseId;

    /**
     * 删除标识 1-删除 0-不删除
     */
    private Integer delFlag;

    /**
     * 不参加活动改为参加活动标识 1-是 0-否
     */
    private Integer activityFlag;


    /**
     * 处方更新标识 1-是 0-否
     */
    private Integer prescriptionFlag;


    /**
     * 权限更新标识 1-是 0-否
     */
    private Integer permissionFlag;


    /**
     * 药品更新标识 1-是 0-否
     */
    private Integer medicationFlag;

    /**
     * 处方图片更新标识 1-是 0-否
     */
    private Integer prescriptionPicUrlsFlag;

    /**
     * 诊断更新标识 1-是 0-否
     */
    private Integer caseDiagnosisFlag;

    /**
     * 检查单更新标识 1-是 0-否
     */
    private Integer checklistUrlsFlag;

    @ApiModelProperty(value = "是否参加临观活动 1-是 0-否")
    private Integer isFollowup;

    @ApiModelProperty(value = "处方药品")
    private List<String> medicationNames;

    @ApiModelProperty(value = "上传人 id")
    private Long uploaderId;

    @ApiModelProperty(value = "用户角色类型 1-患者 2-医生 3-销售 4-医生助手")
    private Integer userRole;

    /**
     * 线下病历诊断信息
     */
    List<DiagnosisDTO> caseDiagnosisList;


    /**
     * 各个角色权限 1表示此角色有权限 0表示无权限
     *
     * 患者上传全部为 1
     * 医生上传（上传、线下观察） doctor 固定为 1，patient、assistant、DoctorAssistant可自定义
     * 销售上传 doctor 固定为 1，assistant、DoctorAssistant 为1， patient 可自定义
     * 销售建档 doctor 固定为 1，assistant、DoctorAssistant 为1， patient 固定为 0
     * 医助上传 doctor 固定为 1，assistant、DoctorAssistant 为1， patient 可自定义
     * 辅助账号上传 doctor固定为 1，DoctorAssistant为1，assistant、patient、可自定义
     */
    private Integer doctorPermission;
    private Integer patientPermission;
    private Integer assistPermission;
    private Integer doctorAssistantPermission;
    private Integer doctorHelperPermission;


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PresOfflineSubmitDTO that = (PresOfflineSubmitDTO) o;
        return Objects.equals(patientId, that.patientId) &&
                Objects.equals(patientName, that.patientName) &&
                Objects.equals(activityTemplateId, that.activityTemplateId) &&
                Objects.equals(diagnosisIds, that.diagnosisIds) &&
                Objects.equals(diagnosisInfoList, that.diagnosisInfoList) &&
                Objects.equals(spuIds, that.spuIds) &&
                Objects.equals(purchaseTime, that.purchaseTime) &&
                Objects.equals(medicineCycle, that.medicineCycle) &&
                Objects.equals(prescriptionPicUrls, that.prescriptionPicUrls) &&
                Objects.equals(checklistUrls, that.checklistUrls) &&
                Objects.equals(ucDoctorId, that.ucDoctorId) &&
                Objects.equals(ucPatientId, that.ucPatientId) &&
                Objects.equals(doctorId, that.doctorId) &&
                Objects.equals(departmentId, that.departmentId) &&
                Objects.equals(uploaderId, that.uploaderId) &&
                Objects.equals(userRole, that.userRole) &&
                Objects.equals(offlineCaseId, that.offlineCaseId) &&
                Objects.equals(delFlag, that.delFlag) &&
                Objects.equals(caseDiagnosisList, that.caseDiagnosisList);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patientId, patientName, activityTemplateId, diagnosisIds, diagnosisInfoList, spuIds, purchaseTime, medicineCycle, prescriptionPicUrls, checklistUrls, ucDoctorId, ucPatientId, doctorId, departmentId, uploaderId, userRole, offlineCaseId, delFlag, caseDiagnosisList);
    }
}
