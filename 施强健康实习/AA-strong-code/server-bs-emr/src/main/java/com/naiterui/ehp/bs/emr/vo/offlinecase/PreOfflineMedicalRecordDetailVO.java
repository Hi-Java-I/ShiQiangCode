package com.naiterui.ehp.bs.emr.vo.offlinecase;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDiseasePre;
import com.naiterui.ehp.bs.emr.enums.NoMedicationEnum;
import com.naiterui.ehp.bs.emr.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.emr.utils.FileNameUtils;
import com.naiterui.ehp.bs.emr.utils.ImageUrlUtil;
import com.naiterui.ehp.bs.emr.utils.StringUtil;
import com.naiterui.ehp.bs.emr.vo.healtharchives.constant.HealthArchivesConstants;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.DiagnosisDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @author liping
 * 预线下病历详情
 */
@Slf4j
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PreOfflineMedicalRecordDetailVO {

    @ApiModelProperty(value = "预线下病历id")
    private String id;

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
    private Long changeBy;

    /**
     * @see com.naiterui.ehp.bs.emr.enums.NoMedicationEnum
     * <p>
     * 暂无用药 1-是 0-否
     */
    private Integer noMedication;

    /**
     * 是否存在未处理过的预线下病历 1-是 0-否
     */
    private Integer preOfflineIsExist;

    @ApiModelProperty(value = "建档标志：0未建档 1已建档")
    private Integer archiveFlag;

    @ApiModelProperty(value = "是否存在需要回显的预病历：0-否 1-是")
    private Integer showPreOfflineIsExist;

    @ApiModelProperty(value = "预病历是否整理 1-是 0-否")
    private Integer dealFlag;

    /**
     * 添加线下病历校验参数
     */
    public void checkSavePreOfflineCase(String filePrefix) throws BusinessException {
        Long userId = UserUtil.getUserId();
        //编辑人信息
        this.setCreateAt(new Date());
        this.setCreateId(userId);
        this.setCreateBy("");
        this.setChangeAt(new Date());
        this.setChangeBy(userId);
        //基础信息校验
        this.checkSavePreOfflineBaseInfo();
        //校验 图片参数
        this.checkImgUrl(filePrefix);
        log.info("最后校验结果：{}", this);
    }

    /**
     * 更新线下病历校验参数
     */
    public void checkUpdatePreOfflineCase(String filePrefix) throws BusinessException {
        Long userId = UserUtil.getUserId();
        //编辑人信息
        this.setChangeAt(new Date());
        this.setChangeBy(userId);
        //基础信息校验
        this.checkSavePreOfflineBaseInfo();
        //校验 图片参数
        this.checkImgUrl(filePrefix);
        log.info("最后校验结果：{}", this);
    }

    /**
     * 校验基本信息，名称信息赋值
     */
    private void checkSavePreOfflineBaseInfo() throws BusinessException {
        //患者、医生信息校验
        AssertUtils.notNull(this.getPatientName(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PARAM_MISS.getValue());
        AssertUtils.notNull(this.getPatientGender(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PARAM_MISS.getValue());
        AssertUtils.notNull(this.getPatientBirth(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PARAM_MISS.getValue());
        AssertUtils.notNull(this.getDiagnosisList(), BusinessExceptionEnum.CASE_PARAM_OFFLINE_PARAM_DIAGNOSIS_MISS.getValue());
        //年龄单位处理
        this.setPatientAgeUnit("岁");
        dealAge();
        AssertUtils.notTrue(this.getDiagnosisList().size() > HealthArchivesConstants.OFFLINE_LIMIT, BusinessExceptionEnum.CASE_PARAM_OFFLINE_MEDICATION_LIMIT.getValue());
        //就诊时间
        AssertUtils.isTrue(CharSequenceUtil.isNotBlank(this.getInquiryTime()), BusinessExceptionEnum.CASE_PARAM_OFFLINE_INQUIRY_TIME.getValue());
        //处方信息处理
        this.checkPrescriptionInfo();
    }

    /**
     * 处方信息处理
     */
    public void checkPrescriptionInfo() {
        //处方信息处理
        PatientDisease.PrescriptionInfo prescriptionInfo = this.getPrescriptionInfo();
        this.setPrescriptionInfo(YesNoEnum.isYes(this.getNoMedication()) ? null : prescriptionInfo);
        if (Objects.nonNull(prescriptionInfo) && (CollUtil.isNotEmpty(prescriptionInfo.getMedicationNames()) || CollUtil.isNotEmpty(prescriptionInfo.getPrescriptionRecomDetailInfoList()))) {
            this.setNoMedication(NoMedicationEnum.NO.getValue());
        } else {
            this.setNoMedication(NoMedicationEnum.YES.getValue());
        }
    }


    /**
     * 处理图片信息
     */
    private void checkImgUrl(String filePrefix) {
        //病历图片
        if (CollectionUtils.isNotEmpty(this.getImgUrlList())) {
            ImageUrlUtil.replaceUrlRemovePrefix(this.getImgUrlList(), filePrefix);
        }
    }

    /**
     * 图片转化
     */
    public void convertImgUrl(String filePrefix, PatientDiseasePre patientDiseasePre) {
        //病历图片
        if (CollUtil.isNotEmpty(this.getImgUrlList())) {
            ImageUrlUtil.replaceUrlAddPrefix(this.getImgUrlList(), filePrefix);
        } else if (CollUtil.isNotEmpty(patientDiseasePre.getImgUrls())) {
            this.setImgUrlList(FileNameUtils.getUrlFileListByUrlList(patientDiseasePre.getImgUrls()));
            ImageUrlUtil.replaceUrlAddPrefix(this.getImgUrlList(), filePrefix);
        }
    }

    public void dealResult(String filePrefix, PatientDiseasePre patientDiseasePre) {
        //图片加前缀
        this.convertImgUrl(filePrefix, patientDiseasePre);
        //处理时间
        this.dealDateTime();
        //处理药品
        log.info("处理结果：{}", JsonUtils.toJSONString(this));
    }

    /**
     * 处理时间
     */
    void dealDateTime() {
        //就诊时间历史数据处理
        String inquiry = Optional.ofNullable(this.getInquiryTime()).orElse(DateUtil.formatDateTime(this.getCreateAt()));
        this.setInquiryTime(DateUtil.formatDate(DateUtil.parseDate(inquiry)));
    }

    void dealAge() {
        // 获取当前日期
        LocalDate currentDate = LocalDate.now();
        // 定义日期格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        // 将字符串解析为LocalDate对象
        LocalDate birthday = LocalDate.parse(this.getPatientBirth(), formatter);
        // 计算年龄
        Period age = Period.between(birthday, currentDate);
        this.setPatientAge(age.getYears());
    }

    /**
     * 更新线下病历时不变的字段
     */
    public void updateByPatientDiseasePre(PatientDiseasePre patientDiseasePre) {
        this.setCreateAt(patientDiseasePre.getCreateAt());
        this.setCreateId(Objects.nonNull(patientDiseasePre.getCreateId()) ? patientDiseasePre.getCreateId() : Long.valueOf(patientDiseasePre.getChangeBy()));
        this.setDealFlag(patientDiseasePre.getDealFlag());
    }

}
