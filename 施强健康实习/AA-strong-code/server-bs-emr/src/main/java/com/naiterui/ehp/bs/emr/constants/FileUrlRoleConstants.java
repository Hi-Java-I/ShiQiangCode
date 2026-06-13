package com.naiterui.ehp.bs.emr.constants;

/**
 * 旧文件迁移七牛云，url路径生成规则
 */
public class FileUrlRoleConstants {
    /**
     * 病例公用路径
     */
    public static final String DOCTOR_PATIENT_EMR_COMMON = "emr";
    /**
     * 医生为患者填写的线上电子病例:emr/doctor/{医生id}/{文件名}
     */
    public static final String DOCTOR_PATIENT_ONLINE_EMR = DOCTOR_PATIENT_EMR_COMMON + "/doctor/%d/%s";

    /**
     * 医生为患者填写的线上电子病例【新】: user/{ucPatientId}/emr/{文件名}
     */
    public static final String DOCTOR_PATIENT_ONLINE_EMR_NEW = "user/%d/emr/%s";

}
