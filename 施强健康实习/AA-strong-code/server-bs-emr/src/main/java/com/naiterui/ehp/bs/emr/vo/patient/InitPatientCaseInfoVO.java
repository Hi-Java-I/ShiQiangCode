package com.naiterui.ehp.bs.emr.vo.patient;

import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.common.vo.cure.DoctorConsultationFeeConfigVo;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.naiterui.ehp.bs.emr.vo.DiagnosisVO;
import com.naiterui.ehp.bs.emr.vo.UsageVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@ApiModel(value = "InitPatientCaseDetailVO", description = "初始化患者病历信息VO")
@Data
public class InitPatientCaseInfoVO {

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "患者性别")
    private String genderStr;

    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    @ApiModelProperty(value = "患者年龄单位")
    private String patientAgeUnit;

    @ApiModelProperty(value = "主诉")
    private String mainComplaint;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "诊断列表")
    private List <DiagnosisVO> diagnosisVOList;

    @ApiModelProperty(value = "中医诊断列表")
    private List <DiagnosisVO> chineseDiagnosis;

    @ApiModelProperty(value = "西医诊断列表")
    private List <DiagnosisVO> westernDiagnosis;

    @ApiModelProperty(value = "患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty(value = "互联网医院")
    private String hospitalName;

    @ApiModelProperty(value = "用法用量")
    private UsageVO usage;

    @ApiModelProperty(value = "问诊诊费相关信息")
    private TreatmentServiceFeeSettingLogResponse treatmentServiceFeeSettingLogResponse;

    @ApiModelProperty(value = "医患诊疗费相关配置信息")
    private DoctorConsultationFeeConfigVo doctorConsultationFeeConfigVo;

    @ApiModelProperty(value = "ID")
    private Long reserveId;

    @ApiModelProperty(value = "复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "预约日期")
    private Date reserveDate;

    @ApiModelProperty(value = "复诊提醒日期具体时间端: 0-未设置 1-上午 2-下午")
    private Integer reserveDateDetail;

    @ApiModelProperty(value = "无需复诊，默认需要复诊")
    private Boolean notNeedReserve = Boolean.FALSE;

    @ApiModelProperty(value = "是否首次开方，true是，false不是")
    private Boolean firstPrescribe = Boolean.FALSE;

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;
}
