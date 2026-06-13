package com.naiterui.ehp.bs.doctor.constants;

/**
 * 旧文件迁移七牛云，url路径生成规则
 *
 * @author lx
 * @date 2022/3/9 17:05
 */
public class FileUrlRoleConstants {
    /**
     * 医生公用文件路径
     */
    public static final String DOCTOR_COMMON = "doctor/images";

    /**
     * 医生团队头像：doctor/images/team/{医生id}/{文件名}
     *
     */
    public static final String DOCTOR_TEAM_HEAD_IMG = DOCTOR_COMMON + "/team/%d/%s";
    /**
     * 医生客户端意见反馈
     */
    public static final String DOCTOR_FEEDBACK = DOCTOR_COMMON + "/feedback/%d/%s";

    /**
     * 医生个人照或头像
     */
    public static final String DOCTOR_PHOTO = DOCTOR_COMMON + "/photo/%d/%s";
    /**
     * 医生工作证
     */
    public static final String DOCTOR_EMCARD = DOCTOR_COMMON + "/emcard/%d/%s";
    /**
     * 医生医师执业证
     */
    public static final String DOCTOR_VOCATECER = DOCTOR_COMMON + "/vocatecer/%d/%s";
    /**
     * 医生身份证正反面
     */
    public static final String DOCTOR_IDCARD = DOCTOR_COMMON + "/idCard/%d/%s";
    /**
     * 医生职称证书
     */
    public static final String DOCTOR_TITLECERTIFICATE = DOCTOR_COMMON + "/titleCertificate/%d/%s";
    /**
     * 医生医师资格证
     */
    public static final String DOCTOR_CERTIFICATELICENCE = DOCTOR_COMMON + "/certificateLicence/%d/%s";
    /**
     * ocr识别图片
     */
    public static final String OCR_IMG = DOCTOR_COMMON + "/ocr/img/%d/%s";
}
