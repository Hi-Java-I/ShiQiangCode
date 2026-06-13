package com.naiterui.ehp.bs.emr.exception;

import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;

/**
 * <pre>
 *     错误码范围：1210xxxx
 * </pre>
 *
 * @author 王泽浩
 * @since 1.0.0
 */
public interface ExceptionCodes extends BaseExceptionCodes {
    /**
     * 患者病例模块
     * 请选择是否哺乳中或怀孕中
     */
    int PREGNANCY_EMPTY = 12100101;
    /**
     * 病历不存在
     */
    int RECORD_NOT_EXIST = 12100102;
    /**
     * 当前病历已经发送给医生，请稍等~
     */
    int RECORD_SEND_YES = 12100103;
    /**
     * 图片张数太多
     */
    int RECORD_PHOTO_MORE = 12100104;
    /**
     * 患者填写量表已从病历中移除
     */
    int PATIENT_SCALE_DEL_YES = 12100105;
    /**
     * 患者填写量表已添加到病历
     */
    int PATIENT_SCALE_ADD_YES = 12100106;
    /**
     * 病历模板不存在
     */
    int EMR_RECORD_TEMPLATE_NO_EXIST = 12100107;
    /**
     * 请选择icd10诊断
     */
    int ICD10_DIAGNOSIS_SELECT = 12100108;
    /**
     * 模板id和模板类型不匹配
     */
    int TEMPLATE_ID_TYPE_NOT_MATCH = 12100109;
    
    /**
     * 发送处方需先开启问诊
     */
    int NEED_APPLY_SESSION = 12100110;


    int UC_ID_GET_ERROR = 12100111;


    int SEND_CASE_FAIL = 12100112;

    /**
     * 等待患者支付问诊
     */
    int WAIT_PATIENT_PAY_SESSION = 12100113;

    /**
     * 等待医生接诊
     */
    int WAIT_DOCTOR_ACCEPT = 12100114;

    /**
     * 当前版本太低，请升级到最新版本
     */
    int UPGRADE_REMIND = 12100115;

}
