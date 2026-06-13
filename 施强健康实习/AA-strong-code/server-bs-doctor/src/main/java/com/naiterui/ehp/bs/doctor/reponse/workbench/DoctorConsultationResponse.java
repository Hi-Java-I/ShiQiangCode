package com.naiterui.ehp.bs.doctor.reponse.workbench;

import lombok.Data;
import java.io.Serializable;

/**
 * @author chengliangliang
 */
@Data
public class DoctorConsultationResponse implements Serializable {

    /**
     * 医生名称
     */
    private String doctorName;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生出诊天数
     */
    private String consultationCnt;

    /**
     * 出诊扫码数
     */
    private Integer consultationScanCodeCount;

    /**
     * 有效扫码数
     */
    private Integer consultationValidScanCodeCount;

    /**
     * 出诊问诊数
     */
    private Integer consultationCount;

    /**
     * 出诊处方数
     */
    private Integer consultationPrescriptionCount;

    /**
     * 销售额
     */
    private String consultationSales;
}
