package com.naiterui.ehp.bs.emr.vo.offlinecase;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
//import com.drstrong.health.common.utils.AssertUtils;
import com.naiterui.ehp.bs.emr.controller.usercenter.util.PatientUtil;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.emr.utils.FileNameUtils;
import com.naiterui.ehp.bs.emr.utils.ImageUrlUtil;
import com.naiterui.ehp.bs.emr.utils.StringUtil;
import com.naiterui.ehp.bs.emr.vo.healtharchives.constant.HealthArchivesConstants;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.BusinessIdDTO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.DiagnosisDTO;
import com.naiterui.ehp.bs.emr.vo.scale.CureReserveOrderVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 补充诊疗记录入参实体类
 */
@Slf4j
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SupplementMedicalRecordDTO extends OfflineMedicalRecordVO {

    @ApiModelProperty("是否修改复诊日 0-未修改 1-已修改  -1-未更新版本")
    private Integer modifyReserveDateFlag;

    @ApiModelProperty("复诊预约入口  2-推送补充诊疗记录卡片 3-患者档案补充诊疗记录")
    private Integer reserveEntry;

    @ApiModelProperty("诊断列表")
    private List<DiagnosisDTO> diagnosisList;

    @ApiModelProperty(value = "复诊提醒类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "复诊日期")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reserveDate;

    @ApiModelProperty(value = "复诊提醒日期具体时间段: 1-上午 2-下午")
    private Integer reserveDateDetail;

    @ApiModelProperty(value = "是否无需复诊，默认false")
    private Boolean notNeedReserve = Boolean.FALSE;

    @ApiModelProperty("病历图片")
    private List<PatientDisease.FileVO> imgUrlList;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("1、医生上传病历 2、医生上传临观病历 3、销售上传 4、销售临观上传 5、患者填写病情描述 6、患者上传 7、医助上传")
    private Integer source;

    @ApiModelProperty("病情描述")
    private String description;

    @ApiModelProperty("检查单文件")
    private List<PatientDisease.FileVO> checklistFileList;

    @ApiModelProperty("图片量表发送记录id")
    private Long surveySendId;

    @ApiModelProperty("图片量表")
    private List<PatientDisease.FileVO> surveySendAnswerList;

    @ApiModelProperty("关联预线下病历id")
    private String preOfflineCaseId;

    @ApiModelProperty("复诊预约信息")
    private CureReserveOrderVO cureReserveOrderVO;

    @ApiModelProperty("是否要完成/失效工单，默认True（对于质检场景需要的参数）")
    private Boolean completeOrInvalidWorkOrder = Boolean.TRUE;

    @ApiModelProperty("工单id，为需求跟踪设计")
    private Long requireFollowWorkOrderId;

    @ApiModelProperty("角色字段")
    private Integer role = AccountTypeEnum.ASSISTANT.getValue();

    @ApiModelProperty("BD核销人用户中心id")
    private Long bdUserUcId;

    @ApiModelProperty("用户角色")
    private Integer userRole;

    @ApiModelProperty("用户中心id")
    private Long ucUserId;

    @ApiModelProperty("ai自动补充诊疗记录记录标识")
    private Integer sourceFlagAi;

    /**
     * 补充门诊病历校验参数
     */
    public void checkSupplementParam(String filePrefix) throws BusinessException {
        AssertUtils.notTrue(patientId == null && super.getUcPatientId() == null, "患者ID不能为空");
        AssertUtils.notTrue(doctorId == null && super.getUcDoctorId() == null, "医生ID不能为空");
        if (Objects.isNull(sourceFlagAi) || sourceFlagAi == 0) {
            AssertUtils.notTrue(CollectionUtil.isEmpty(diagnosisList), "diagnosisList诊断不能为空");
        }

        // 复诊日期必填校验
        if (!Objects.equals(notNeedReserve, Boolean.TRUE)) {
            AssertUtils.isTrue(Objects.nonNull(reserveDate), "复诊日期不能为空");
        }
        // 用药参数必填项校验
        if (Objects.equals(getNoMedication(), 0)) {
            AssertUtils.isTrue(Objects.nonNull(getPrescriptionInfo()), "用药信息不能为空");
            AssertUtils.isTrue(CollectionUtil.isNotEmpty(getPrescriptionInfo().getMedicationNames()), "处方药品不能为空");
            AssertUtils.isTrue(Objects.nonNull(getPrescriptionInfo().getBeginTime()), "用药开始时间不能为空");
            AssertUtils.isTrue(Objects.nonNull(getPrescriptionInfo().getEndTime()), "用药结束时间不能为空");
            AssertUtils.isTrue(Objects.nonNull(getPrescriptionInfo().getMedicineCycle()), "用药周期不能为空");
        }


        AssertUtils.notTrue(reserveDate != null
                        && reserveDate.before(cn.hutool.core.date.DateUtil.beginOfDay(new Date())),
                "复诊日期必须大于等于今天");

        AssertUtils.notTrue(reserveDateDetail != null
                        && (reserveDateDetail > 2 || reserveDateDetail < 1),
                "日期具体时间格式有误，请检查数据");

        AssertUtils.notTrue(revisitType != null
                        && (revisitType > 2 || revisitType < 1),
                "复诊类型格式有误，请检查数据");

        Long userId = Objects.nonNull(ucUserId) ? ucUserId : UserUtil.getUserId();
        Integer role = Objects.nonNull(userRole) ? userRole : UserUtil.getRole();

        // 设置操作类型：1-医生上传线下病历 2-医生线下观察 3-患者上传线下病历 4-患者病情描述 5-医助上传线下病历 6-销售上传线下病历 7-销售建档 8-医生上传临观病历 9销售上传临观病历 10辅助账号上传线下病例
        this.setOperation(role);

        //设置默认值
        //编辑人信息
        this.setChangeAt(new Date());
        this.setChangeName(this.getUploader());
        this.setUploaderId(userId);
        this.setUploaderType(role);

        //设置默认值
        this.setIsFollowup(HealthArchivesConstants.NO);
        this.setIsPrescription(HealthArchivesConstants.NO);

        //上传人信息、创建
        this.setCreateAt(new Date());
        this.setCreateBy(this.getUploader());
        this.setCreateId(userId);
        this.setCreateType(role);

        //基础信息校验
        // this.checkSaveOfflineBaseInfo();

        //诊断名称提取
        List<DiagnosisDTO> diagnosisDtoList = this.getDiagnosisList();
        this.setOfflineDiagnosis(diagnosisDtoList.stream().map(DiagnosisDTO::getDiagnosisName).collect(Collectors.joining(HealthArchivesConstants.DIAGNOSIS_JOIN_STR)));


        //校验 图片参数
        this.checkImgUrl(filePrefix);

        //根据角色校验参数、赋值
        //this.checkAndFillUcUserIdByRole(userId, role);

        //权限相关
        // this.checkSaveOfflinePermission();
        this.dealPermission();

        if (reserveDate != null && reserveDateDetail != null) {
            this.setReserveDate(DateUtil.mergeReverseDate(reserveDate, reserveDateDetail));
        }

        // 处方信息处理
        PrescriptionInfo prescriptionInfo = this.getPrescriptionInfo();
        if (Objects.nonNull(prescriptionInfo)) {
            AssertUtils.notNull(prescriptionInfo.getBeginTime(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());
            AssertUtils.notNull(prescriptionInfo.getMedicineCycle(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());
            AssertUtils.notNull(prescriptionInfo.getEndTime(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());
            AssertUtils.isTrue(CollUtil.isNotEmpty(prescriptionInfo.getMedicationNames()), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());
            this.setIsPrescription(HealthArchivesConstants.YES);
            this.setMedicationNames(prescriptionInfo.getMedicationNames());
        } else {
            this.setIsPrescription(YesNoEnum.NO.getValue());
        }

        if (this.reserveEntry == null) {
            reserveEntry = 2;
        }
        if (modifyReserveDateFlag == null) {
            modifyReserveDateFlag = -1;
        }
        AssertUtils.notTrue(modifyReserveDateFlag > 1 || modifyReserveDateFlag < -1, "复诊预约日期修改标识参数异常，请检查数据");

        log.info("最后校验结果：{}", this);
    }

    /**
     * 补充门诊病历校验参数无鉴权
     */
    public void checkSupplementParamNotAuth(String filePrefix) throws BusinessException {
        AssertUtils.notTrue(patientId == null && super.getUcPatientId() == null, "患者ID不能为空");
        AssertUtils.notTrue(doctorId == null && super.getUcDoctorId() == null, "医生ID不能为空");
        AssertUtils.notTrue(CollectionUtil.isEmpty(diagnosisList), "diagnosisList诊断不能为空");

        // 复诊日期必填校验
        if (!Objects.equals(notNeedReserve, Boolean.TRUE)) {
            AssertUtils.isTrue(Objects.nonNull(reserveDate), "复诊日期不能为空");
        }
        // 用药参数必填项校验
        if (Objects.equals(getNoMedication(), 0)) {
            AssertUtils.isTrue(Objects.nonNull(getPrescriptionInfo()), "用药信息不能为空");
            AssertUtils.isTrue(CollectionUtil.isNotEmpty(getPrescriptionInfo().getMedicationNames()), "处方药品不能为空");
            AssertUtils.isTrue(Objects.nonNull(getPrescriptionInfo().getBeginTime()), "用药开始时间不能为空");
            AssertUtils.isTrue(Objects.nonNull(getPrescriptionInfo().getEndTime()), "用药结束时间不能为空");
            AssertUtils.isTrue(Objects.nonNull(getPrescriptionInfo().getMedicineCycle()), "用药周期不能为空");
        }


        AssertUtils.notTrue(reserveDate != null
                        && reserveDate.before(cn.hutool.core.date.DateUtil.beginOfDay(new Date())),
                "复诊日期必须大于等于今天");

        AssertUtils.notTrue(reserveDateDetail != null
                        && (reserveDateDetail > 2 || reserveDateDetail < 1),
                "日期具体时间格式有误，请检查数据");

        AssertUtils.notTrue(revisitType != null
                        && (revisitType > 2 || revisitType < 1),
                "复诊类型格式有误，请检查数据");

        Long userId = this.bdUserUcId;
        Integer role = this.role;

        // 设置操作类型：1-医生上传线下病历 2-医生线下观察 3-患者上传线下病历 4-患者病情描述 5-医助上传线下病历 6-销售上传线下病历 7-销售建档 8-医生上传临观病历 9销售上传临观病历 10辅助账号上传线下病例
        this.setOperation(role);

        //设置默认值
        //编辑人信息
        this.setChangeAt(new Date());
        this.setChangeName(this.getUploader());
        this.setUploaderId(userId);
        this.setUploaderType(role);

        //设置默认值
        this.setIsFollowup(HealthArchivesConstants.NO);
        this.setIsPrescription(HealthArchivesConstants.NO);

        //上传人信息、创建
        this.setCreateAt(new Date());
        this.setCreateBy(this.getUploader());
        this.setCreateId(userId);
        this.setCreateType(role);

        //基础信息校验
        // this.checkSaveOfflineBaseInfo();

        //诊断名称提取
        List<DiagnosisDTO> diagnosisDtoList = this.getDiagnosisList();
        this.setOfflineDiagnosis(diagnosisDtoList.stream().map(DiagnosisDTO::getDiagnosisName).collect(Collectors.joining(HealthArchivesConstants.DIAGNOSIS_JOIN_STR)));


        //校验 图片参数
        this.checkImgUrl(filePrefix);

        //根据角色校验参数、赋值
        //this.checkAndFillUcUserIdByRole(userId, role);

        //权限相关
        // this.checkSaveOfflinePermission();
        this.dealPermission();

        if (reserveDate != null && reserveDateDetail != null) {
            this.setReserveDate(DateUtil.mergeReverseDate(reserveDate, reserveDateDetail));
        }

        // 处方信息处理
        PrescriptionInfo prescriptionInfo = this.getPrescriptionInfo();
        if (Objects.nonNull(prescriptionInfo)) {
            AssertUtils.notNull(prescriptionInfo.getBeginTime(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());
            AssertUtils.notNull(prescriptionInfo.getMedicineCycle(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());
            AssertUtils.notNull(prescriptionInfo.getEndTime(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());
            AssertUtils.isTrue(CollUtil.isNotEmpty(prescriptionInfo.getMedicationNames()), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());
            this.setIsPrescription(HealthArchivesConstants.YES);
            this.setMedicationNames(prescriptionInfo.getMedicationNames());
        } else {
            this.setIsPrescription(YesNoEnum.NO.getValue());
        }

        if (this.reserveEntry == null) {
            reserveEntry = 2;
        }
        if (modifyReserveDateFlag == null) {
            modifyReserveDateFlag = -1;
        }
        AssertUtils.notTrue(modifyReserveDateFlag > 1 || modifyReserveDateFlag < -1, "复诊预约日期修改标识参数异常，请检查数据");

        log.info("最后校验结果：{}", this);
    }

    private Integer setOperation(Integer role) {

        // 操作类型：1-医生上传线下病历 2-医生线下观察 3-患者上传线下病历 4-患者病情描述 5-医助上传线下病历 6-销售上传线下病历 7-销售建档 8-医生上传临观病历 9销售上传临观病历 10辅助账号上传线下病例
        if (AccountTypeEnum.isDoctor(role)) {
            this.setOperateType(1);
        }
        if (AccountTypeEnum.isPatient(role)) {
            this.setOperateType(3);
        }
        if (AccountTypeEnum.isDoctorAssistant(role)) {
            this.setOperateType(5);
        }
        if (AccountTypeEnum.isAssistant(role)) {
            this.setOperateType(6);
        }
        if (AccountTypeEnum.isDoctorHelper(role)) {
            this.setOperateType(10);
        }
        return role;
    }

    /**
     * 添加线下病历校验参数
     */
    public void checkSaveOfflineCase(String filePrefix) throws BusinessException {
        Long userId = UserUtil.getUserId();
        Integer role = UserUtil.getRole();

        //设置默认值
        this.fillDefaultValue(userId, role);
        //上传人信息、创建
        this.setCreateAt(new Date());
        this.setCreateBy(this.getUploader());
        this.setCreateId(userId);
        this.setCreateType(role);

        //基础信息校验
        this.checkSaveOfflineBaseInfo();

        //校验 图片参数
        this.checkImgUrl(filePrefix);

        //根据角色校验参数、赋值
        this.checkAndFillUcUserIdByRole(userId, role);

        //权限相关
        this.checkSaveOfflinePermission();
        log.info("最后校验结果：{}", this);
    }

    /**
     * 更新线下病历校验参数
     */
    public void checkUpdateOfflineCase(String filePrefix) throws BusinessException {
        Long userId = UserUtil.getUserId();
        Integer role = UserUtil.getRole();

        //设置默认值
        this.fillDefaultValue(userId, role);

        //基础信息校验
        this.checkSaveOfflineBaseInfo();

        //校验 图片参数
        this.checkImgUrl(filePrefix);

        //根据角色校验参数、赋值
        this.checkAndFillUcUserIdByRole(userId, role);

        //权限相关
        this.checkSaveOfflinePermission();
        log.info("最后校验结果：{}", this);
    }

    /**
     * 根据角色校验参数、赋值
     */
    private void checkAndFillUcUserIdByRole(Long userId, Integer role) {
        log.info("根据角色校验参数，当前角色：{}", role);
        switch (role) {
            case HealthArchivesConstants.ACCOUNT_TYPE_PATIENT:
                //新增时校验
                if (Objects.isNull(this.getId())) {
                    AssertUtils.isTrue(HealthArchivesConstants.OPERATE_TYPE_PATIENT_UPLOAD == this.getOperateType() ||
                            HealthArchivesConstants.OPERATE_TYPE_PATIENT_DESCRIPTION == this.getOperateType(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SAVE.getValue());
                }
                AssertUtils.notNull(this.getUcDoctorId(), BusinessExceptionEnum.CASE_PARAM_UC_DOCTOR_NOT_EXIT.getValue());
                //更新时候不校验 群组id,前端说获取不到群组ID，暂时去除此校验
                this.setUcPatientId(String.valueOf(userId));
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR:
                //新增时校验
                if (Objects.isNull(this.getId())) {
                    AssertUtils.isTrue(HealthArchivesConstants.OPERATE_TYPE_DOCTOR_UPLOAD == this.getOperateType() ||
                            HealthArchivesConstants.OPERATE_TYPE_DOCTOR_OFFLINE_OBSERVATION == this.getOperateType() ||
                            HealthArchivesConstants.OPERATE_TYPE_DOCTOR_UPLOAD_FOLLOWUP == this.getOperateType(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SAVE.getValue());
                }
                AssertUtils.notNull(this.getUcPatientId(), BusinessExceptionEnum.CASE_PARAM_UC_PATIENT_NOT_EXIT.getValue());
                this.setUcDoctorId(userId);
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_ASSISTANT:
                //新增时校验
                if (Objects.isNull(this.getId())) {
                    AssertUtils.isTrue(HealthArchivesConstants.OPERATE_TYPE_DOCTOR_ASSISTANT_UPLOAD == this.getOperateType(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SAVE.getValue());
                }
                AssertUtils.notNull(this.getUcPatientId(), BusinessExceptionEnum.CASE_PARAM_UC_PATIENT_NOT_EXIT.getValue());
                AssertUtils.notNull(this.getUcDoctorId(), BusinessExceptionEnum.CASE_PARAM_UC_DOCTOR_NOT_EXIT.getValue());
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_ASSISTANT:
                //新增时校验
                if (Objects.isNull(this.getId())) {
                    AssertUtils.isTrue(HealthArchivesConstants.OPERATE_TYPE_ASSISTANT_UPLOAD == this.getOperateType() ||
                            HealthArchivesConstants.OPERATE_TYPE_ASSISTANT_FILE == this.getOperateType() ||
                            HealthArchivesConstants.OPERATE_TYPE_ASSISTANT_UPLOAD_FOLLOWUP == this.getOperateType(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SAVE.getValue());
                }
                AssertUtils.notNull(this.getUcPatientId(), BusinessExceptionEnum.CASE_PARAM_UC_PATIENT_NOT_EXIT.getValue());
                AssertUtils.notNull(this.getUcDoctorId(), BusinessExceptionEnum.CASE_PARAM_UC_DOCTOR_NOT_EXIT.getValue());
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_HELPER:
                //新增时校验
                if (Objects.isNull(this.getId())) {
                    AssertUtils.isTrue(HealthArchivesConstants.OPERATE_TYPE_DOCTOR_HELPER_UPLOAD == this.getOperateType(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PERMISSION_SAVE.getValue());
                }
                AssertUtils.notNull(this.getUcPatientId(), BusinessExceptionEnum.CASE_PARAM_UC_PATIENT_NOT_EXIT.getValue());
                AssertUtils.notNull(this.getUcDoctorId(), BusinessExceptionEnum.CASE_PARAM_UC_DOCTOR_NOT_EXIT.getValue());
                break;
            default:
                break;
        }

        BusinessIdDTO businessId = PatientUtil.getBusinessId(this.getUcDoctorId(), this.getUcPatientId());
        Long doctorId = businessId.getDoctorId();
        Long patientId = businessId.getPatientId();
        log.info("业务id转换，doctorId={}， patientId={}", doctorId, patientId);
        if (Objects.isNull(doctorId) || Objects.isNull(patientId)) {
            log.error("上传线下病历医患id转换异常！,ucPatientId:{}, ucDoctorId:{}, patientId:{}, doctorId:{}", this.getUcDoctorId(), this.getUcPatientId(), patientId, doctorId);
            throw new BusinessException(BusinessExceptionEnum.CASE_PARAM_OFFLINE_PARAM_MISS.getCode(), "医患信息获取异常！请联系客服处理");
        }
        this.setDoctorId(doctorId);
        this.setPatientId(patientId);

        if (Objects.equals(this.getNoMedication(), 0) && (CollectionUtils.isEmpty(this.getMedicationNames()))) {
            throw new BusinessException(BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getCode(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());
        }
    }

    /**
     * 设置默认值
     */
    private void fillDefaultValue(Long userId, Integer role) {
        AssertUtils.notNull(this.getUploader(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_UPLOADER_NOT_EXIT.getValue());
        this.setUploader(StringUtil.getName(this.getUploader()));

        //编辑人信息
        this.setChangeAt(new Date());
        this.setChangeName(this.getUploader());
        this.setUploaderId(userId);
        this.setUploaderType(role);

        //设置默认值
        this.setIsFollowup(HealthArchivesConstants.NO);
        this.setIsPrescription(HealthArchivesConstants.NO);
    }

    /**
     * 校验基本信息，名称信息赋值
     */
    private void checkSaveOfflineBaseInfo() throws BusinessException {
        //来源
        AssertUtils.notNull(this.getOperateType(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_OPERATE_TYPE_NOT_EXIT.getValue());

        //患者、医生信息校验
        AssertUtils.notNull(this.getPatientName(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PARAM_MISS.getValue());
        AssertUtils.notNull(this.getPatientGender(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PARAM_MISS.getValue());
        AssertUtils.notNull(this.getPatientAge(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PARAM_MISS.getValue());
        AssertUtils.notNull(this.getDiagnosisList(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PARAM_DIAGNOSIS_MISS.getValue());
        //年龄单位处理
        this.setPatientAgeUnit(Objects.nonNull(this.getPatientAgeUnit()) ? this.getPatientAgeUnit() : "岁");
        AssertUtils.notTrue(this.getDiagnosisList().size() > HealthArchivesConstants.OFFLINE_LIMIT, BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_LIMIT.getValue());
        //就诊时间
        AssertUtils.isTrue(CharSequenceUtil.isNotBlank(this.getInquiryTime()), BusinessExceptionEnum.CASE_PARAM_OFFLINE_INQUIRY_TIME.getValue());

        //诊断名称提取
        List<DiagnosisDTO> diagnosisDtoList = this.getDiagnosisList();
        this.setOfflineDiagnosis(diagnosisDtoList.stream().map(DiagnosisDTO::getDiagnosisName).collect(Collectors.joining(HealthArchivesConstants.DIAGNOSIS_JOIN_STR)));

        //处方信息处理
        this.checkPrescriptionInfo();
    }

    /**
     * 处方信息处理
     */
    public void checkPrescriptionInfo() {
        //处方信息处理
        PrescriptionInfo prescriptionInfo = this.getPrescriptionInfo();
        this.setPrescriptionInfo(YesNoEnum.isYes(this.getNoMedication()) ? null : prescriptionInfo);
        if (Objects.nonNull(prescriptionInfo)) {
            AssertUtils.notNull(prescriptionInfo.getBeginTime(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());
            AssertUtils.notNull(prescriptionInfo.getMedicineCycle(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());
            AssertUtils.notNull(prescriptionInfo.getEndTime(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());
            AssertUtils.isTrue(CollUtil.isNotEmpty(prescriptionInfo.getMedicationNames()) || CollUtil.isNotEmpty(prescriptionInfo.getPrescriptionRecomDetailInfoList()), BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_NOT_EXIT.getValue());

            this.setIsPrescription(HealthArchivesConstants.YES);

            //校验临观活动
            this.checkActivity(prescriptionInfo);

            this.setMedicationNames(prescriptionInfo.getMedicationNames());
        } else {
            this.setIsFollowup(YesNoEnum.NO.getValue());
            this.setIsPrescription(YesNoEnum.NO.getValue());
            this.setPrescriptionInfo(null);
            this.setMedicationNames(null);
        }
    }

    /**
     * 校验临观活动
     */
    private void checkActivity(PrescriptionInfo prescriptionInfo) {
        //活动id不为 0
        Long activityId = Objects.nonNull(prescriptionInfo.getActivityId()) ? prescriptionInfo.getActivityId() : HealthArchivesConstants.OFFLINE_NO_ACTIVITY;
        //活动id赋值
        prescriptionInfo.setActivityId(activityId);

        //校验活动状态
        PatientUtil.checkActivityStatus(activityId);

        if (prescriptionInfo.getActivityId() == HealthArchivesConstants.OFFLINE_NO_ACTIVITY
                || prescriptionInfo.getActivityId() == HealthArchivesConstants.OFFLINE_NO_ACTIVITY_BACK) {
            //医助端不参加活动兼容处理 (-1 -> 0)
            activityId = HealthArchivesConstants.OFFLINE_NO_ACTIVITY;
            prescriptionInfo.setActivityId(HealthArchivesConstants.OFFLINE_NO_ACTIVITY);
            prescriptionInfo.setActivityName(HealthArchivesConstants.OFFLINE_NO_ACTIVITY_STR);
        }
        this.setPrescriptionInfo(prescriptionInfo);
        //临观病历处方校验
        List<PrescriptionRecomDetailInfo> prescriptionRecomDetailInfoList = Optional.ofNullable(prescriptionInfo.getPrescriptionRecomDetailInfoList()).orElse(new ArrayList<>());
        if (!Objects.equals(HealthArchivesConstants.OFFLINE_NO_ACTIVITY, activityId)) {
            this.setIsFollowup(HealthArchivesConstants.YES);
            AssertUtils.notNull(prescriptionInfo.getPrescriptionRecomDetailInfoList(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PRESCRIPTION_MISS.getValue());
            AssertUtils.notNull(prescriptionInfo.getPrescriptionRecommendId(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PRESCRIPTION_MISS.getValue());
            AssertUtils.notNull(prescriptionInfo.getPrescriptionRecommendName(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PRESCRIPTION_MISS.getValue());

            List<String> prescriptionRecomNameList = prescriptionRecomDetailInfoList.stream().map(PrescriptionRecomDetailInfo::getMedicineName).collect(Collectors.toList());
            this.setMedicationNames(prescriptionRecomNameList);
            prescriptionInfo.setMedicationNames(prescriptionRecomNameList);
        } else {
            //临观处方兼容非临观处方
            List<String> medicationNameList = Optional.ofNullable(prescriptionInfo.getMedicationNames()).orElse(new ArrayList<>());
            medicationNameList = CollUtil.isNotEmpty(medicationNameList) ? medicationNameList : prescriptionRecomDetailInfoList.stream().map(PrescriptionRecomDetailInfo::getMedicineName).collect(Collectors.toList());
            this.setMedicationNames(medicationNameList);
            prescriptionInfo.setMedicationNames(medicationNameList);
            AssertUtils.isTrue(medicationNameList.size() <= HealthArchivesConstants.OFFLINE_LIMIT, BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_LIMIT.getValue());
        }
        AssertUtils.notNull(prescriptionInfo.getMedicationNames(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PRESCRIPTION_MISS.getValue());
    }

    /**
     * 处理图片信息
     */
    private void checkImgUrl(String filePrefix) {
        //病历图片
        if (CollectionUtils.isNotEmpty(this.getImgUrlList())) {
            ImageUrlUtil.replaceUrlRemovePrefix(this.getImgUrlList(), filePrefix);
        }
        //检查单图片
        if (CollectionUtils.isNotEmpty(this.getChecklistFileList())) {
            ImageUrlUtil.replaceUrlRemovePrefix(this.getChecklistFileList(), filePrefix);
        }
        //处方图片
        PrescriptionInfo prescriptionInfo = this.getPrescriptionInfo();
        if (Objects.nonNull(prescriptionInfo) && CollectionUtils.isNotEmpty(prescriptionInfo.getPrescriptionImageList())) {
            ImageUrlUtil.replaceUrlRemovePrefix(prescriptionInfo.getPrescriptionImageList(), filePrefix);
        }
    }


    /**
     * 根据操作类型校验参数
     */
    public void checkSaveOfflinePermission() throws BusinessException {
        //根据操作类型校验参数、赋值
        switch (this.getOperateType()) {
            case HealthArchivesConstants.OPERATE_TYPE_DOCTOR_UPLOAD:
                AssertUtils.notNull(this.getPatientPermission(), BusinessExceptionEnum.CASE_PARAM_PERMISSION_PATIENT_NOT_EXIT.getValue());
                AssertUtils.notNull(this.getDoctorAssistantPermission(), BusinessExceptionEnum.CASE_PARAM_PERMISSION_DOCTOR_ASSISTANT_NOT_EXIT.getValue());
                log.info("医生上传线下处方，设置医助、患者权限, DoctorAssistantPermission={}, PatientPermission={}, createBy={}", this.getDoctorAssistantPermission(), this.getPatientPermission(), this.getCreateBy() + this.getUploader());
                this.setAssistPermission(this.getDoctorAssistantPermission());
                this.setDoctorHelperPermission(HealthArchivesConstants.YES);
                this.setDoctorPermission(HealthArchivesConstants.YES);
                break;
            case HealthArchivesConstants.OPERATE_TYPE_DOCTOR_OFFLINE_OBSERVATION:
                //线下观察，处方信息必填
                this.checkOfflinePrescription();
                AssertUtils.notNull(this.getPatientPermission(), BusinessExceptionEnum.CASE_PARAM_PERMISSION_PATIENT_NOT_EXIT.getValue());
                AssertUtils.notNull(this.getDoctorAssistantPermission(), BusinessExceptionEnum.CASE_PARAM_PERMISSION_DOCTOR_ASSISTANT_NOT_EXIT.getValue());
                log.info("医生线下观察，设置医助、患者权限, DoctorAssistantPermission={}, PatientPermission={}, createBy={}", this.getDoctorAssistantPermission(), this.getPatientPermission(), this.getCreateBy() + this.getUploader());
                this.setAssistPermission(this.getDoctorAssistantPermission());
                this.setDoctorPermission(HealthArchivesConstants.YES);
                break;
            case HealthArchivesConstants.OPERATE_TYPE_PATIENT_UPLOAD:
            case HealthArchivesConstants.OPERATE_TYPE_DOCTOR_UPLOAD_FOLLOWUP:
            case HealthArchivesConstants.OPERATE_TYPE_ASSISTANT_UPLOAD_FOLLOWUP:
                log.info("上传线下处方，所有人可见, createBy={}", this.getCreateBy() + this.getUploader());
                this.setAllSee();
                break;
            case HealthArchivesConstants.OPERATE_TYPE_PATIENT_DESCRIPTION:
                AssertUtils.notNull(this.getDescription(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_DESCRIPTION_NOT_EXIT.getValue());
                log.info("患者填写病情描述，所有人可见, createBy={}", this.getCreateBy() + this.getUploader());
                this.setAllSee();
                break;
            case HealthArchivesConstants.OPERATE_TYPE_ASSISTANT_FILE:
                log.info("销售建档，设置患者权限：PatientPermission={} createBy={}", this.getPatientPermission(), this.getCreateBy() + this.getUploader());
                this.setAssistPermission(HealthArchivesConstants.YES);
                this.setDoctorAssistantPermission(HealthArchivesConstants.YES);
                this.setDoctorPermission(HealthArchivesConstants.YES);
                break;
            case HealthArchivesConstants.OPERATE_TYPE_DOCTOR_ASSISTANT_UPLOAD:
            case HealthArchivesConstants.OPERATE_TYPE_ASSISTANT_UPLOAD:
                log.info("医助/销售上传线下处方，设置患者权限：PatientPermission={}, createBy={}", this.getPatientPermission(), this.getCreateBy() + this.getUploader());
                this.setAssistPermission(HealthArchivesConstants.YES);
                this.setDoctorAssistantPermission(HealthArchivesConstants.YES);
                this.setDoctorPermission(HealthArchivesConstants.YES);
                break;
            case HealthArchivesConstants.OPERATE_TYPE_DOCTOR_HELPER_UPLOAD:
                AssertUtils.notNull(this.getPatientPermission(), BusinessExceptionEnum.CASE_PARAM_PERMISSION_PATIENT_NOT_EXIT.getValue());
                AssertUtils.notNull(this.getDoctorAssistantPermission(), BusinessExceptionEnum.CASE_PARAM_PERMISSION_DOCTOR_ASSISTANT_NOT_EXIT.getValue());
                log.info("辅助账号上传线下处方，设置医助、患者权限, DoctorAssistantPermission={}, PatientPermission={}, createBy={}", this.getDoctorAssistantPermission(), this.getPatientPermission(), this.getCreateBy() + this.getUploader());
                this.setAssistPermission(this.getDoctorAssistantPermission());
                this.setDoctorHelperPermission(HealthArchivesConstants.YES);
                this.setDoctorPermission(HealthArchivesConstants.YES);
                break;
            default:
                break;
        }
    }

    /**
     * 校验处方信息
     */
    private void checkOfflinePrescription() throws BusinessException {
        AssertUtils.notNull(this.getPrescriptionInfo(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PRESCRIPTION_MISS.getValue());
        PrescriptionInfo prescriptionInfo = this.getPrescriptionInfo();
        AssertUtils.notNull(prescriptionInfo.getActivityId(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PRESCRIPTION_ACTIVITY_MISS.getValue());
        AssertUtils.notNull(prescriptionInfo.getActivityName(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PRESCRIPTION_ACTIVITY_MISS.getValue());
        AssertUtils.notNull(prescriptionInfo.getBeginTime(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PRESCRIPTION_BEGIN_MISS.getValue());
        AssertUtils.notNull(prescriptionInfo.getMedicineCycle(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PRESCRIPTION_CYCLE_MISS.getValue());
        AssertUtils.notNull(prescriptionInfo.getEndTime(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PRESCRIPTION_END_MISS.getValue());
    }


    /**
     * 设置所有人可见
     */
    private void setAllSee() {
        //销售建档、患者上传所有人可见
        this.setDoctorPermission(HealthArchivesConstants.YES);
        this.setPatientPermission(HealthArchivesConstants.YES);
        this.setAssistPermission(HealthArchivesConstants.YES);
        this.setDoctorAssistantPermission(HealthArchivesConstants.YES);
        this.setDoctorHelperPermission(HealthArchivesConstants.YES);
    }

    /**
     * 图片转化
     */
    public void convertImgUrl(String filePrefix, PatientDisease patientDisease) {
        //病历图片
        if (CollUtil.isNotEmpty(this.getImgUrlList())) {
            ImageUrlUtil.replaceUrlAddPrefix(this.getImgUrlList(), filePrefix);
        } else if (CollUtil.isNotEmpty(patientDisease.getImgUrls())) {
            this.setImgUrlList(FileNameUtils.getUrlFileListByUrlList(patientDisease.getImgUrls()));
            ImageUrlUtil.replaceUrlAddPrefix(this.getImgUrlList(), filePrefix);
        }
        //检查单图片
        if (CollUtil.isNotEmpty(this.getChecklistFileList())) {
            ImageUrlUtil.replaceUrlAddPrefix(this.getChecklistFileList(), filePrefix);
        } else if (CollUtil.isNotEmpty(patientDisease.getCheckList())) {
            this.setChecklistFileList(FileNameUtils.getUrlFileListByUrlList(patientDisease.getCheckList()));
            ImageUrlUtil.replaceUrlAddPrefix(this.getChecklistFileList(), filePrefix);
        }
        //处方图片
        PrescriptionInfo prescriptionInfo = this.getPrescriptionInfo();
        PatientDisease.PrescriptionInfo patientDiseasePrescriptionInfo = patientDisease.getPrescriptionInfo();
        if (Objects.nonNull(prescriptionInfo) && (CollUtil.isNotEmpty(prescriptionInfo.getPrescriptionImageList()))) {
            ImageUrlUtil.replaceUrlAddPrefix(prescriptionInfo.getPrescriptionImageList(), filePrefix);
        } else if (Objects.nonNull(prescriptionInfo) && Objects.nonNull(patientDiseasePrescriptionInfo) && (CollUtil.isNotEmpty(patientDiseasePrescriptionInfo.getPrescriptionImages()))) {
            prescriptionInfo.setPrescriptionImageList(FileNameUtils.getUrlFileListByUrlList(patientDiseasePrescriptionInfo.getPrescriptionImages()));
            ImageUrlUtil.replaceUrlAddPrefix(prescriptionInfo.getPrescriptionImageList(), filePrefix);
        }
    }

    public void dealResult(String filePrefix, PatientDisease patientDisease) {
        //图片加前缀
        this.convertImgUrl(filePrefix, patientDisease);
        this.checkNoMedication();

        //处理时间
        this.dealDateTime();

        //处理药品
        this.dealHisMedication();

        log.info("处理结果：{}", JsonUtils.toJSONString(this));
    }

    private void dealHisMedication() {
        if (YesNoEnum.isYes(this.getIsFollowup()) && Objects.nonNull(this.getPrescriptionInfo()) && CollUtil.isEmpty(this.getPrescriptionInfo().getPrescriptionRecomDetailInfoList()) && CollUtil.isNotEmpty(this.getMedicationNames())) {
            PrescriptionInfo prescriptionInfo = this.getPrescriptionInfo();
            List<PrescriptionRecomDetailInfo> list = this.getMedicationNames().stream()
                    .map(medicationName -> PrescriptionRecomDetailInfo.builder().medicineName(medicationName).build())
                    .collect(Collectors.toList());
            prescriptionInfo.setPrescriptionRecomDetailInfoList(list);
        }
    }

    public void checkUpdate() {
        AssertUtils.notNull(this.getId(), "病历id不能为空");
        AssertUtils.notTrue(!AccountTypeEnum.isDoctorAssistant(this.getUploaderType()), "暂无权限修改");
    }
}
