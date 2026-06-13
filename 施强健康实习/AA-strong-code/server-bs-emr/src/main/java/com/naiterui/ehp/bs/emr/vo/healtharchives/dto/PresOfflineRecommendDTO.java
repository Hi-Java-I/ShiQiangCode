package com.naiterui.ehp.bs.emr.vo.healtharchives.dto;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.utils.JsonUtils;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.constant.HealthArchivesConstants;
import com.naiterui.ehp.bs.emr.vo.offlinecase.OfflineMedicalRecordDetailVO;
import com.naiterui.ehp.bs.emr.vo.offlinecase.OfflineMedicalRecordVO;
import com.naiterui.ehp.bs.emr.vo.offlinecase.SupplementMedicalRecordDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.*;
import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 线下处方参数
 *
 * @author zws
 */
@Accessors(chain = true)
@Data
@Slf4j
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PresOfflineRecommendDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("线下处方id")
    private Long id;

    @ApiModelProperty("处方笺编号")
    private String serialNumber;

    @ApiModelProperty(value = "患者id", required = true)
    @NotNull(message = "患者ID不能为空")
    private Long patientId;

    @ApiModelProperty(value = "患者名称", required = true)
    @NotEmpty(message = "患者姓名不能为空")
    private String patientName;

    @ApiModelProperty(value = "就诊人id", required = false)
    private Long patientProfileId;


    @ApiModelProperty(value = "活动模板id", required = true)
    @NotNull(message = "活动模板id不能为空")
    private Long activityTemplateId;

    @ApiModelProperty(value = "诊断id", required = true)
    @NotNull(message = "诊断id不能为空")
    private List<Long> diagnosisIds;

    @ApiModelProperty(value = "诊断信息", required = true)
    private List<DiagnosisRecomVO> diagnosisInfoList;

    @ApiModelProperty(value = "处方药品spuIds列表", required = true)
    @Size(min = 1, message = "处方图片列表不能为空")
    private List<Long> spuIds;

    @ApiModelProperty(value = "购药时间", required = true)
    @NotNull(message = "购药时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date purchaseTime;

    @ApiModelProperty(value = "用药周期 1-90天", required = true)
    @NotNull(message = "用药周期不能为空")
    @Max(value = 90, message = "用药周期不能超过90天")
    @Min(value = 1, message = "用药周期不能小于1天")
    private Integer medicineCycle;

    @ApiModelProperty(value = "处方图片列表", required = true)
    @Size(min = 1, message = "处方图片列表不能为空")
    private List<PatientDisease.FileVO> prescriptionPicUrlList;

    @ApiModelProperty(value = "检查单图片列表", required = true)
    private List<PatientDisease.FileVO> checklistUrlList;

    @ApiModelProperty("图片量表发送记录id")
    private Long surveySendId;

    @ApiModelProperty("图片量表")
    private List<PatientDisease.FileVO> surveySendAnswerList;

    @ApiModelProperty(value = "活动模板名称， 前端不需要传， 传了也不用", required = false)
    private String activityTemplateName;


    private Long ucDoctorId;

    private Long ucPatientId;

    private Long doctorId;

    @ApiModelProperty("线下病历id")
    private String offlineCaseId;

    @ApiModelProperty("删除标识 1-删除 0-不删除")
    private Integer delFlag;

    @ApiModelProperty("参加活动改为参加活动标识 1-是 0-否")
    private Integer activityFlag;

    @ApiModelProperty("处方更新标识 1-是 0-否")
    private Integer prescriptionFlag;

    @ApiModelProperty("权限更新标识 1-是 0-否")
    private Integer permissionFlag;

    @ApiModelProperty("药品更新标识 1-是 0-否")
    private Integer medicationFlag;

    @ApiModelProperty("处方图片更新标识 1-是 0-否")
    private Integer prescriptionPicUrlsFlag;

    @ApiModelProperty("诊断更新标识 1-是 0-否")
    private Integer caseDiagnosisFlag;

    @ApiModelProperty("检查单更新标识 1-是 0-否")
    private Integer checklistUrlsFlag;

    @ApiModelProperty(value = "是否参加临观活动 1-是 0-否")
    private Integer isFollowup;

    @ApiModelProperty(value = "处方药品")
    private List<String> medicationNames;

    @ApiModelProperty("处方药品skuCode 和medicationNames一一对应 数量相同  没有默认值为空字符串")
    private List<String> skuCodeList;

    @ApiModelProperty("处方药品ID  和medicationNames一一对应 数量相同  没有默认值为 0")
    private List<Long> skuIdList;

    @ApiModelProperty("开始时间")
    private Date beginTime;

    @ApiModelProperty("结束时间")
    private Date endTime;

    @ApiModelProperty(value = "上传人 id")
    private Long uploaderId;

    @ApiModelProperty(value = "用户角色类型 1-患者 2-医生 3-销售 4-医生助手")
    private Integer userRole;

    @ApiModelProperty("线下病历诊断信息")
    List<DiagnosisDTO> caseDiagnosisList;


    /**
     * 各个角色权限 1表示此角色有权限 0表示无权限
     * <p>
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


    /**
     * 通过线下病历构建线下处方
     */
    public static PresOfflineRecommendDTO buildByOfflineMedicalRecordDetailVO(OfflineMedicalRecordDetailVO offlineMedicalRecordDetailVO) {
        OfflineMedicalRecordVO.PrescriptionInfo prescriptionInfo = offlineMedicalRecordDetailVO.getPrescriptionInfo();
        if (Objects.isNull(prescriptionInfo)) {
            return null;
        }
        List<OfflineMedicalRecordVO.PrescriptionRecomDetailInfo> prescriptionRecomDetailInfoList = Optional.ofNullable(prescriptionInfo.getPrescriptionRecomDetailInfoList()).orElse(new ArrayList<>());
        List<Long> spuIdList = prescriptionRecomDetailInfoList.stream().map(OfflineMedicalRecordVO.PrescriptionRecomDetailInfo::getSpuId).collect(Collectors.toList());
        prescriptionInfo.setSpuIds(spuIdList);

        Long activityId = prescriptionInfo.getActivityId();
        PresOfflineRecommendDTO build = PresOfflineRecommendDTO.builder()
                .activityTemplateId(Objects.nonNull(activityId) ? activityId : HealthArchivesConstants.OFFLINE_NO_ACTIVITY)
                .activityTemplateName(prescriptionInfo.getActivityName())
                .caseDiagnosisList(offlineMedicalRecordDetailVO.getDiagnosisList())
                .spuIds(prescriptionInfo.getSpuIds())
                .purchaseTime(prescriptionInfo.getBeginTime())
                .medicineCycle(prescriptionInfo.getMedicineCycle())
                .prescriptionPicUrlList(offlineMedicalRecordDetailVO.getImgUrlList())
                .medicationNames(prescriptionInfo.getMedicationNames())
                .checklistUrlList(offlineMedicalRecordDetailVO.getChecklistFileList())
                .surveySendId(offlineMedicalRecordDetailVO.getSurveySendId())
                .surveySendAnswerList(offlineMedicalRecordDetailVO.getSurveySendAnswerList())
                .uploaderId(offlineMedicalRecordDetailVO.getUploaderId())
                .userRole(offlineMedicalRecordDetailVO.getUploaderType())
                .isFollowup(offlineMedicalRecordDetailVO.getIsFollowup())
                .offlineCaseId(offlineMedicalRecordDetailVO.getId())
                .build();
        BeanUtil.copyProperties(offlineMedicalRecordDetailVO, build);
        log.info("线下病历对象:{}", JsonUtils.toJSONString(build));
        return build;
    }

    /**
     * 通过线下病历构建线下处方
     */
    public static PresOfflineRecommendDTO buildByOfflineMedicalRecordDetailVO(SupplementMedicalRecordDTO supplementMedicalRecordDTO) {
        OfflineMedicalRecordVO.PrescriptionInfo prescriptionInfo = supplementMedicalRecordDTO.getPrescriptionInfo();
        if (Objects.isNull(prescriptionInfo)) {
            return null;
        }
        List<OfflineMedicalRecordVO.PrescriptionRecomDetailInfo> prescriptionRecomDetailInfoList = Optional.ofNullable(prescriptionInfo.getPrescriptionRecomDetailInfoList()).orElse(new ArrayList<>());
        List<Long> spuIdList = prescriptionRecomDetailInfoList.stream().map(OfflineMedicalRecordVO.PrescriptionRecomDetailInfo::getSpuId).collect(Collectors.toList());
        prescriptionInfo.setSpuIds(spuIdList);

        Long activityId = prescriptionInfo.getActivityId();
        PresOfflineRecommendDTO build = PresOfflineRecommendDTO.builder()
                .activityTemplateId(Objects.nonNull(activityId) ? activityId : HealthArchivesConstants.OFFLINE_NO_ACTIVITY)
                .activityTemplateName(prescriptionInfo.getActivityName())
                .caseDiagnosisList(supplementMedicalRecordDTO.getDiagnosisList())
                .spuIds(prescriptionInfo.getSpuIds())
                .patientProfileId(supplementMedicalRecordDTO.getPatientProfileId())
                .purchaseTime(prescriptionInfo.getBeginTime())
                .medicineCycle(prescriptionInfo.getMedicineCycle())
                .prescriptionPicUrlList(supplementMedicalRecordDTO.getImgUrlList())
                .medicationNames(prescriptionInfo.getMedicationNames())
                .skuIdList(prescriptionInfo.getSkuIdList())
                .skuCodeList(prescriptionInfo.getSkuCodeList())
                .beginTime(prescriptionInfo.getBeginTime())
                .endTime(prescriptionInfo.getEndTime())
                .checklistUrlList(supplementMedicalRecordDTO.getChecklistFileList())
                .surveySendId(supplementMedicalRecordDTO.getSurveySendId())
                .surveySendAnswerList(supplementMedicalRecordDTO.getSurveySendAnswerList())
                .uploaderId(supplementMedicalRecordDTO.getUploaderId())
                .userRole(supplementMedicalRecordDTO.getUploaderType())
                .isFollowup(supplementMedicalRecordDTO.getIsFollowup())
                .offlineCaseId(supplementMedicalRecordDTO.getId())
                .build();
        BeanUtil.copyProperties(supplementMedicalRecordDTO, build);
        log.info("线下病历对象:{}", JsonUtils.toJSONString(build));
        return build;
    }

    /**
     * 设置需要更新的字段
     */
    public void dealParam(PatientDisease update, PatientDisease old) {
        this.setPrescriptionPicUrlsFlag(YesNoEnum.YES.getValue());
        this.setChecklistUrlsFlag(YesNoEnum.YES.getValue());
        if (!YesNoEnum.isYes(update.getIsFollowup()) && !YesNoEnum.isYes(old.getIsFollowup())) {
            this.setMedicationFlag(YesNoEnum.YES.getValue());
        }
        //已参加活动不可修改
        this.setActivityFlag(HealthArchivesConstants.NO);

        this.setDelFlag(YesNoEnum.NO.getValue());
    }
}
