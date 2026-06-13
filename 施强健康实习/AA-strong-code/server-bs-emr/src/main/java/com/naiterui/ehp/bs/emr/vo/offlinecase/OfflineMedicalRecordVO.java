package com.naiterui.ehp.bs.emr.vo.offlinecase;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.enums.NoMedicationEnum;
import com.naiterui.ehp.bs.emr.utils.StringUtil;
import com.naiterui.ehp.bs.emr.vo.healtharchives.HealthArchivesParam;
import com.naiterui.ehp.bs.emr.vo.healtharchives.constant.HealthArchivesConstants;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.BusinessIdDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zws
 * 线下病历
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Slf4j
@JsonIgnoreProperties(ignoreUnknown = true)
public class OfflineMedicalRecordVO {

    private String id;

    @ApiModelProperty("患者用户中心Id")
    private Long ucPatientId;

    public void setUcPatientId(String ucPatientId) {
        this.ucPatientId = UserUtil.getUcUserIdByEmUserId(ucPatientId);
    }

    @ApiModelProperty("医生用户中心Id")
    private Long ucDoctorId;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("患者年龄单位")
    private String patientAgeUnit;

    @ApiModelProperty("患者性别，0:女，1:男")
    private Integer patientGender;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("诊断名称")
    private String offlineDiagnosis;

    @ApiModelProperty(value = "复诊日期")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reserveDate;

    @ApiModelProperty(value = "是否无需复诊，默认false,由于历史代码原因,这里和数据库字段无法对应起来,会影响该类的子类字段")
    private Boolean notNeedReserveFlag;

    /**
     * 复诊预约单ID
     */
    private Long reserveId;

    @ApiModelProperty("就诊时间")
    private String inquiryTime;

    @ApiModelProperty("创建时间/上传时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createAt;

    @ApiModelProperty("操作人")
    private String createBy;

    @ApiModelProperty("创建人id")
    private Long createId;

    @ApiModelProperty("创建人类型")
    private Integer createType;

    @ApiModelProperty("上传人 id")
    private Long uploaderId;

    @ApiModelProperty("上传人:名字")
    private String uploader;

    @ApiModelProperty("上传人类型")
    private Integer uploaderType;

    @ApiModelProperty("编辑时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date changeAt;

    @ApiModelProperty("编辑人姓名")
    private String changeName;

    @ApiModelProperty("群组id （患者上传必填）")
    private String groupId;

    @ApiModelProperty("处方药品(返回前端使用)")
    private List<String> medicationNames;

    @ApiModelProperty("暂无用药 1-是 0-否")
    private Integer noMedication;

    @ApiModelProperty("操作类型：1-医生上传线下病历 2-医生线下观察 3-患者上传线下病历 4-患者病情描述 5-医助上传线下病历 6-销售上传线下病历 7-销售建档 8-医生上传临观病历 9销售上传临观病历 10辅助账号上传线下病例 13金华市中心医院his病历")
    private Integer operateType;

    @ApiModelProperty("是否临观活动 1-是 0-否")
    private Integer isFollowup;

    @ApiModelProperty("是否包含处方 1-是 0-否")
    private Integer isPrescription;

    @ApiModelProperty("线下处方药品信息")
    private OfflineMedicalRecordVO.PrescriptionInfo prescriptionInfo;

    @ApiModelProperty("操作权限")
    private SupplementMedicalRecordOperationVO supplementMedicalRecordOperationVO;

    /**
     * 是否编辑过 0-否 1-是
     */
    private Integer updateFlag;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PrescriptionInfo {

        @ApiModelProperty("活动Id 不参加活动传 -1")
        private Long activityId;

        @ApiModelProperty(value = "处方药品spuIds列表", required = true)
        private List<Long> spuIds;

        @ApiModelProperty("活动名称")
        private String activityName;

        @ApiModelProperty("处方药品")
        private List<String> medicationNames;

        @ApiModelProperty("处方药品skuCode 和medicationNames一一对应 数量相同  没有默认值为空字符串")
        private List<String> skuCodeList;

        @ApiModelProperty("处方药品ID  和medicationNames一一对应 数量相同  没有默认值为 0")
        private List<Long> skuIdList;

        @ApiModelProperty("用药周期，单位 天")
        private Integer medicineCycle;

        @ApiModelProperty("开始时间")
        @JsonInclude(JsonInclude.Include.NON_DEFAULT)
        private Date beginTime;

        @ApiModelProperty("结束时间")
        @JsonInclude(JsonInclude.Include.NON_DEFAULT)
        private Date endTime;

        @ApiModelProperty("处方图片")
        private List<PatientDisease.FileVO> prescriptionImageList;

        @ApiModelProperty("活动处方id")
        private Long prescriptionRecommendId;

        @ApiModelProperty("活动处方名")
        private String prescriptionRecommendName;

        @ApiModelProperty("临观药品")
        private List<PrescriptionRecomDetailInfo> prescriptionRecomDetailInfoList;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PrescriptionRecomDetailInfo implements Serializable {

        private Long id;

        @ApiModelProperty("药品Id")
        private Long medicineId;

        @ApiModelProperty("spuId")
        private Long spuId;

        @ApiModelProperty("药品CODE")
        private String medicineCode;

        @ApiModelProperty("药品名称")
        private String medicineName;

        @ApiModelProperty("药品数量")
        private Integer medicineNum;

        @ApiModelProperty("用药周期")
        private Double medicineCycle;

        @ApiModelProperty("用药周期单位")
        private String medicineCycleUnit;
    }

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

    @ApiModelProperty("是否可编辑 1-是 0-否")
    private Integer audit;

    @ApiModelProperty("合作医院患者pid")
    private String pid;

    @ApiModelProperty("医院id")
    private Long hospitalId;

    /**
     * 兼容以前的患者上传的线下病历权限，默认都可见
     */
    public void dealPermission() {
        if (Objects.isNull(this.getDoctorPermission())) {
            this.setDoctorPermission(1);
        }
        if (Objects.isNull(this.getPatientPermission())) {
            this.setPatientPermission(1);
        }
        if (Objects.isNull(this.getAssistPermission())) {
            this.setAssistPermission(1);
        }
        if (Objects.isNull(this.getDoctorAssistantPermission())) {
            this.setDoctorAssistantPermission(1);
        }
        if (Objects.isNull(this.getDoctorHelperPermission())) {
            this.setDoctorHelperPermission(1);
        }
    }

    public boolean checkPermission(Integer roleType) {
        if (AccountTypeEnum.isDoctor(roleType)) {
            return YesNoEnum.isYes(this.doctorPermission);
        }
        if (AccountTypeEnum.isPatient(roleType)) {
            return YesNoEnum.isYes(this.patientPermission);
        }
        if (AccountTypeEnum.isAssistant(roleType)) {
            return YesNoEnum.isYes(this.assistPermission);
        }
        if (AccountTypeEnum.isDoctorAssistant(roleType)) {
            return YesNoEnum.isYes(this.doctorAssistantPermission);
        }
        if (AccountTypeEnum.isDoctorHelper(roleType)) {
            return YesNoEnum.isYes(this.doctorHelperPermission);
        }
        return false;
    }

    /**
     * 构建返回对象
     */
    public static OfflineMedicalRecordVO buildByBusinessIdDtoAndRecomUserInfoBoAndHealthArchivesParam(BusinessIdDTO businessId, RecomUserInfoBO userInfoForRecom, HealthArchivesParam param) {
        RecomPatientBO patient = userInfoForRecom.getPatient();

        return OfflineMedicalRecordVO.builder()
                .doctorId(businessId.getDoctorId())
                .ucDoctorId(param.getUcDoctorId())
                .patientId(businessId.getPatientId())
                .ucPatientId(param.getUcPatientId())
                .patientName(patient.getName())
                .patientAge(patient.getAge())
                .patientAgeUnit(patient.getPreciseAgeUnit())
                .patientGender(patient.getGender())
                .build();
    }

    /**
     * 更新时编辑校验(可见即可编辑)
     */
    public static void checkAudit(OfflineMedicalRecordVO offlineMedicalRecordVO, PatientDisease patientDisease) {
        if (Objects.isNull(offlineMedicalRecordVO)) {
            return;
        }
        Integer role = UserUtil.getRole();
        //可见即可编辑
        offlineMedicalRecordVO.setAudit(HealthArchivesConstants.NO);
        AccountTypeEnum accountType = AccountTypeEnum.getByValue(role);
        switch (accountType) {
            case PATIENT:
                offlineMedicalRecordVO.setAudit(patientDisease.getPatientPermission());
                //患者非本人 不可编辑
                if (YesNoEnum.isYes(offlineMedicalRecordVO.getAudit()) && AccountTypeEnum.isPatient(offlineMedicalRecordVO.getCreateType())) {
                    offlineMedicalRecordVO.setAudit(HealthArchivesConstants.YES);
                } else {
                    offlineMedicalRecordVO.setAudit(HealthArchivesConstants.NO);
                    log.info("非本人上传，不可编辑线下病历 caseId：{}, 上传角色：{}", offlineMedicalRecordVO.getId(), offlineMedicalRecordVO.getCreateType());
                }
                break;
            case DOCTOR:
                offlineMedicalRecordVO.setAudit(patientDisease.getDoctorPermission());
                break;
            case ASSISTANT:
                offlineMedicalRecordVO.setAudit(patientDisease.getAssistPermission());
                break;
            case DOCTOR_ASSISTANT:
                offlineMedicalRecordVO.setAudit(patientDisease.getDoctorAssistantPermission());
                break;
            case DOCTOR_HELPER:
                offlineMedicalRecordVO.setAudit(patientDisease.getDoctorHelperPermission());
                break;
            case CMS:
                offlineMedicalRecordVO.setAudit(YesNoEnum.YES.getValue());
                break;
            default:
                throw new BusinessException(-1, ResultStatus.INVALID_CLIENT.getMessage());
        }
    }

    /**
     * 校验编辑权限
     */
    public static void checkAudit(List<OfflineMedicalRecordVO> offlineMedicalRecordVoList) {
        if (CollectionUtils.isEmpty(offlineMedicalRecordVoList)) {
            return;
        }
        Integer role = UserUtil.getRole();
        for (OfflineMedicalRecordVO offlineMedicalRecordVO : offlineMedicalRecordVoList) {
            //可见即可编辑
            offlineMedicalRecordVO.setAudit(HealthArchivesConstants.NO);
            offlineMedicalRecordVO.setCreateType(Objects.nonNull(offlineMedicalRecordVO.getCreateType()) ? offlineMedicalRecordVO.getCreateType() : offlineMedicalRecordVO.getUploaderType());
            AccountTypeEnum accountType = AccountTypeEnum.getByValue(role);
            switch (accountType) {
                case PATIENT:
                    offlineMedicalRecordVO.setAudit(offlineMedicalRecordVO.getPatientPermission());
                    //患者非本人 不可编辑
                    if (YesNoEnum.isYes(offlineMedicalRecordVO.getAudit()) && AccountTypeEnum.isPatient(offlineMedicalRecordVO.getCreateType())) {
                        offlineMedicalRecordVO.setAudit(HealthArchivesConstants.YES);
                    } else {
                        log.info("非本人上传，不可编辑线下病历 caseId：{}, 上传角色：{}", offlineMedicalRecordVO.getId(), offlineMedicalRecordVO.getCreateType());
                    }
                    break;
                case DOCTOR:
                    offlineMedicalRecordVO.setAudit(offlineMedicalRecordVO.getDoctorPermission());
                    break;
                case ASSISTANT:
                    offlineMedicalRecordVO.setAudit(offlineMedicalRecordVO.getAssistPermission());
                    break;
                case DOCTOR_ASSISTANT:
                case CMS:
                    offlineMedicalRecordVO.setAudit(offlineMedicalRecordVO.getDoctorAssistantPermission());
                    break;
                case DOCTOR_HELPER:
                    offlineMedicalRecordVO.setAudit(offlineMedicalRecordVO.getDoctorHelperPermission());
                    break;
                default:
                    throw new BusinessException(-1, ResultStatus.INVALID_CLIENT.getMessage());
            }
        }
    }

    /**
     * 线下病历列表
     */
    public static List<OfflineMedicalRecordVO> buildOfflineMedicalRecordVoList(List<PatientDisease> patientDiseaseList) {
        List<OfflineMedicalRecordVO> offlineMedicalRecordVoList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(patientDiseaseList)) {
            //外层药品信息赋值
            Map<String, PatientDisease> patientDiseaseMap = patientDiseaseList.stream().collect(Collectors.toMap(PatientDisease::getId, Function.identity()));
            offlineMedicalRecordVoList = BeanUtil.copyToList(patientDiseaseList, OfflineMedicalRecordVO.class);

            //校验是否可编辑
            OfflineMedicalRecordVO.checkAudit(offlineMedicalRecordVoList);

            offlineMedicalRecordVoList.forEach(o -> {
                PatientDisease patientDisease = Optional.ofNullable(patientDiseaseMap.get(o.getId())).orElse(new PatientDisease());
                PatientDisease.PrescriptionInfo prescriptionInfo = patientDisease.getPrescriptionInfo();
                if (Objects.nonNull(prescriptionInfo)) {
                    o.setMedicationNames(prescriptionInfo.getMedicationNames());
                }
                if (Objects.nonNull(patientDisease.getNotNeedReserve())) {
                    o.setNotNeedReserveFlag(Objects.equals(patientDisease.getNotNeedReserve(), 1));
                }
                //处理历史数据
                o.updateByPatientDisease(patientDisease);
                o.checkNoMedication();
                //处理就诊时间
                o.dealDateTime();
                o.dealUpdateField();
            });
        }
        return offlineMedicalRecordVoList;
    }

    public void checkNoMedication() {
        if (Objects.nonNull(this.getNoMedication())) {
            return;
        }
        if (CollUtil.isNotEmpty(this.getMedicationNames()) || (Objects.nonNull(this.getPrescriptionInfo()) && CollUtil.isNotEmpty(this.getPrescriptionInfo().getPrescriptionRecomDetailInfoList()))) {
            this.setNoMedication(NoMedicationEnum.NO.getValue());
        } else {
            this.setNoMedication(NoMedicationEnum.YES.getValue());
        }
    }

    /**
     * 处理时间
     */
    void dealDateTime() {
        //就诊时间历史数据处理
        String inquiry = StringUtils.isBlank(this.getInquiryTime()) ? DateUtil.formatDateTime(this.getCreateAt()) : this.getInquiryTime();
//        String inquiry = Optional.ofNullable(this.getInquiryTime()).orElse(DateUtil.formatDateTime(this.getCreateAt()));
        this.setInquiryTime(DateUtil.formatDate(DateUtil.parseDate(inquiry)));
    }

    /**
     * 处理编辑展示相关信息
     */
    public void dealUpdateField() {
        if (Objects.equals(this.getCreateAt(), this.getChangeAt()) || Objects.isNull(this.getChangeAt())) {
            this.setChangeAt(null);
            this.setChangeName(null);
            this.setUploaderId(null);
            this.setUploaderType(null);
            this.setUploader(null);
        }
    }

    /**
     * 更新线下病历时不变的字段
     */
    public void updateByPatientDisease(PatientDisease patientDisease) {
        //来源不可修改
        this.setOperateType(patientDisease.getOperateType());

        //年龄单位默认值统一在次处理
        this.setPatientAgeUnit(Objects.nonNull(this.getPatientAgeUnit()) ? this.getPatientAgeUnit() : "岁");
        this.setCreateAt(patientDisease.getCreateAt());
        this.setCreateBy(StringUtil.getName(patientDisease.getCreateBy()));
        this.setCreateId(Objects.nonNull(patientDisease.getCreateId()) ? patientDisease.getCreateId() : patientDisease.getUploaderId());
        this.setCreateType(Objects.nonNull(patientDisease.getCreateType()) ? patientDisease.getCreateType() : patientDisease.getUploaderType());

        //权限不可编辑
        this.setPatientPermission(patientDisease.getPatientPermission());
        this.setDoctorPermission(patientDisease.getDoctorPermission());
        this.setDoctorAssistantPermission(patientDisease.getDoctorAssistantPermission());
        this.setAssistPermission(patientDisease.getAssistPermission());
        this.setDoctorHelperPermission(patientDisease.getDoctorHelperPermission());
    }

    public boolean checkCurrentRolePermission(Integer role) {
        if (Objects.equals(HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR, role)) {
            return Objects.equals(1, doctorPermission);
        } else if (Objects.equals(HealthArchivesConstants.ACCOUNT_TYPE_PATIENT, role)) {
            return Objects.equals(1, patientPermission);
        } else if (Objects.equals(HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_ASSISTANT, role)) {
            return Objects.equals(1, doctorAssistantPermission);
        } else if (Objects.equals(HealthArchivesConstants.ACCOUNT_TYPE_ASSISTANT, role)) {
            return Objects.equals(1, assistPermission);
        } else if (Objects.equals(HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_HELPER, role)) {
            return Objects.equals(1, doctorHelperPermission);
        } else {
            return false;
        }
    }
}
