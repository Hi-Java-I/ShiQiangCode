package com.naiterui.ehp.bs.recommend.vo.crm;

import java.io.Serializable;
import java.util.List;

import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomInfo;
import com.naiterui.ehp.bs.recommend.vo.prescription.sign.SignNotifyToCRMVO;

/**
 * 推荐处方笺信息同步CRM参数
 *
 * @author mudou
 * @since 2.9.0
 */
public class RecomSyncParamVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 4272881303056974607L;

    // 推荐id
    private Long recomId;
    // 医生ID
    private Long doctorId;
    // 医生姓名
    private String doctorName;
    // 医生手机号码
    private String doctorPhone;
    // 患者ID
    private Long patientId;
    // 患者姓名
    private String patientName;
    // 患者手机号码
    private String patientPhone;
    // 推荐时间
    private Long recomTime;
    // 处方单编号
    private String ordonnanceNo;
    // 是否审核 1是 2否
    private Integer isAudit;
    // 是否药师签名 1 是 2否
    private Integer isSign;
    // 是否输入ping码 1是2否
    private Integer isPing;
    // 药师签名时间
    private Long signTime;
    // 药师名称
    private String apothecaryName;
    // 处方签标题
    private String prescriptionTitle;
    // 处方单图片数组
    private String[] prescriptionImg;
    // 医生签名状态 1 签名 2未签名 3 失败
    private Integer doctorSignState;

    // GDCA已签署-签署单号
    private String signSerial;
    // GDCA已签署-文件数组
    private List<SignNotifyToCRMVO.SignedFile> signedFiles;

    //医生备案状态：1/未备案，2/已备案——【CRM3.3.0-by gongbaoqiang 2018-11-01】
    private Integer doctorRecordStatus;

    //处方类型：1/正常， 2/异常——【CRM3.3.0-by gongbaoqiang 2018-11-01】
    private Integer recomType;

    //安全限购类型集合：1/安全用量.....（以后可扩展其他类型，多种时逗号隔开）——【CRM3.3.0-by gongbaoqiang 2018-11-01】
    private String safeTypes;
    /**
     * CRM医生签名状态-已签名
     */
    public static final Integer DOCTOR_SIGN_STATE_SIGNED = 1;
    /**
     * CRM医生签名状态-未签名
     */
    public static final Integer DOCTOR_SIGN_STATE_UNSIGNED = 2;
    /**
     * CRM医生签名状态-已签名
     */
    public static final Integer DOCTOR_SIGN_STATE_FAILED = 3;

    /**
     * 医生未备案
     */
    public static final Integer DOCTOR_RECORD_STATUS_DEFAULT = 1;
    /**
     * 医生已备案
     */
    public static final Integer DOCTOR_RECORD_STATUS_SUCCESS = 2;
    /**
     * 处方类型：正常
     */
    public static final Integer RECOM_TYPE_DEFAULT = 1;
    /**
     * 处方类型：异常
     */
    public static final Integer RECOM_TYPE_EXCEPTION = 2;


    /**
     * CRM医生签名状态值映射转换
     * RecomSyncParamVO.getCrmDoctorSignState()
     *
     * @param doctorSignStatus
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年8月4日
     * @since 2.9.0
     */

    public static Integer getCrmDoctorSignState(Integer doctorSignStatus) {
        Integer doctorSignState = DOCTOR_SIGN_STATE_UNSIGNED;

        switch (doctorSignStatus) {
            // 不需要签名(非备案)
            case DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_UNNEED:
                doctorSignState = DOCTOR_SIGN_STATE_UNSIGNED;
                break;

            // 未签名(已备案)
            case DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_UNDO:
                doctorSignState = DOCTOR_SIGN_STATE_UNSIGNED;
                break;

            // 已签名(已备案)
            case DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_DONE:
                doctorSignState = DOCTOR_SIGN_STATE_SIGNED;
                break;

            // 签名失败(已备案)
            case DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_FAIL:
                doctorSignState = DOCTOR_SIGN_STATE_FAILED;
                break;

            default:
                break;
        }

        return doctorSignState;
    }

    /**
     * 转换CRM处方审核开关
     * RecomSyncParamVO.getCrmIsAudit()
     *
     * @param checkingConfig
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年8月4日
     * @since 2.9.0
     */
    public static Integer getCrmIsAudit(Integer checkingConfig) {

        int isAudit = CrmRecomSettingVO.AUDIT_TYPE_AUTO;
        switch (checkingConfig) {
            case DrMedicationRecomInfo.AUDIT_TYPE_AUTO:
                isAudit = CrmRecomSettingVO.AUDIT_TYPE_AUTO;
                break;

            case DrMedicationRecomInfo.AUDIT_TYPE_MANUAL:
                isAudit = CrmRecomSettingVO.AUDIT_TYPE_MANUAL;
                break;

            default:
                break;
        }

        return isAudit;
    }

    /**
     * 转换CRM药师电子签名开关
     * RecomSyncParamVO.getCrmIsSign()
     *
     * @param pharmacistSignStatus
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年8月4日
     * @since 2.9.0
     */
    public static Integer getCrmIsSign(Integer pharmacistSignStatus) {

        int isSign = CrmRecomSettingVO.RECOM_SIGN_OFF;
        switch (pharmacistSignStatus) {
            case DrMedicationRecomInfo.PHARMACIST_SIGN_CONFIG_OFF:
                isSign = CrmRecomSettingVO.RECOM_SIGN_OFF;
                break;

            case DrMedicationRecomInfo.PHARMACIST_SIGN_CONFIG_ON:
                isSign = CrmRecomSettingVO.RECOM_SIGN_ON;
                break;

            default:
                break;
        }

        return isSign;
    }

    /**
     * 转换CRM处方审核pin码开关
     * RecomSyncParamVO.getCrmIsPing()
     *
     * @param checkingPinStatus
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年8月4日
     * @since 2.9.0
     */
    public static Integer getCrmIsPing(Integer checkingPinStatus) {

        int isPing = CrmRecomSettingVO.RECOM_PIN_OFF;
        switch (checkingPinStatus) {
            case DrMedicationRecomInfo.CHECKING_PIN_STATUS_OFF:
                isPing = CrmRecomSettingVO.RECOM_PIN_OFF;
                break;

            case DrMedicationRecomInfo.CHECKING_PIN_STATUS_ON:
                isPing = CrmRecomSettingVO.RECOM_PIN_ON;
                break;

            default:
                break;
        }
        return isPing;
    }


    public RecomSyncParamVO() {
        super();
    }

    public RecomSyncParamVO(Long recomId, Long doctorId, String doctorName, String doctorPhone, Long patientId, String patientName,
                            String patientPhone, Integer status, Long recomTime, String ordonnanceNo, Integer isAudit, Integer isSign,
                            Integer isPing, Long signTime,
                            String apothecaryName, String prescriptionTitle, String[] prescriptionImg, Integer doctorSignState) {
        super();
        this.recomId = recomId;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.doctorPhone = doctorPhone;
        this.patientId = patientId;
        this.patientName = patientName;
        this.patientPhone = patientPhone;
        this.recomTime = recomTime;
        this.ordonnanceNo = ordonnanceNo;
        this.isAudit = isAudit;
        this.isSign = isSign;
        this.isPing = isPing;
        this.signTime = signTime;
        this.apothecaryName = apothecaryName;
        this.prescriptionTitle = prescriptionTitle;
        this.prescriptionImg = prescriptionImg;
        this.doctorSignState = doctorSignState;
    }

    public Long getRecomId() {
        return recomId;
    }

    public void setRecomId(Long recomId) {
        this.recomId = recomId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getDoctorPhone() {
        return doctorPhone;
    }

    public void setDoctorPhone(String doctorPhone) {
        this.doctorPhone = doctorPhone;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getPatientPhone() {
        return patientPhone;
    }

    public void setPatientPhone(String patientPhone) {
        this.patientPhone = patientPhone;
    }

    public Long getRecomTime() {
        return recomTime;
    }

    public void setRecomTime(Long recomTime) {
        this.recomTime = recomTime;
    }

    public String getOrdonnanceNo() {
        return ordonnanceNo;
    }

    public void setOrdonnanceNo(String ordonnanceNo) {
        this.ordonnanceNo = ordonnanceNo;
    }

    public Integer getIsAudit() {
        return isAudit;
    }

    public void setIsAudit(Integer isAudit) {
        this.isAudit = isAudit;
    }

    public Integer getIsSign() {
        return isSign;
    }

    public void setIsSign(Integer isSign) {
        this.isSign = isSign;
    }

    public Integer getIsPing() {
        return isPing;
    }

    public void setIsPing(Integer isPing) {
        this.isPing = isPing;
    }

    public Long getSignTime() {
        return signTime;
    }

    public void setSignTime(Long signTime) {
        this.signTime = signTime;
    }

    public String getApothecaryName() {
        return apothecaryName;
    }

    public void setApothecaryName(String apothecaryName) {
        this.apothecaryName = apothecaryName;
    }

    public String getPrescriptionTitle() {
        return prescriptionTitle;
    }

    public void setPrescriptionTitle(String prescriptionTitle) {
        this.prescriptionTitle = prescriptionTitle;
    }

    public String[] getPrescriptionImg() {
        return prescriptionImg;
    }

    public void setPrescriptionImg(String[] prescriptionImg) {
        this.prescriptionImg = prescriptionImg;
    }

    public Integer getDoctorSignState() {
        return doctorSignState;
    }

    public void setDoctorSignState(Integer doctorSignState) {
        this.doctorSignState = doctorSignState;
    }

    public String getSignSerial() {
        return signSerial;
    }

    public void setSignSerial(String signSerial) {
        this.signSerial = signSerial;
    }

    public List<SignNotifyToCRMVO.SignedFile> getSignedFiles() {
        return signedFiles;
    }

    public void setSignedFiles(List<SignNotifyToCRMVO.SignedFile> signedFiles) {
        this.signedFiles = signedFiles;
    }

    public Integer getDoctorRecordStatus() {
        return doctorRecordStatus;
    }

    public void setDoctorRecordStatus(Integer doctorRecordStatus) {
        this.doctorRecordStatus = doctorRecordStatus;
    }

    public Integer getRecomType() {
        return recomType;
    }

    public void setRecomType(Integer recomType) {
        this.recomType = recomType;
    }

    public String getSafeTypes() {
        return safeTypes;
    }

    public void setSafeTypes(String safeTypes) {
        this.safeTypes = safeTypes;
    }
}
