package com.drstrong.health.file.enums;

import java.util.Objects;

/**
 * 文件业务类型
 */
public enum  FileBusinessTypeEnum {

    /**
     * 聊天图片,路径格式：chat/群组id/环信文件路径
     * 【不在本服务服务维护，在health-im-msg_product服务维护规则，此处只枚举这个规则】
     */
    CHAT_FILE(10,"chat/%s/%s","chat"),
    /**
     * 用户头像,路径格式：user/用户id/head-img
     */
    USER_HEAD_IMG(0,"user/%d/head-img","head-img"),
    /**
     * 患者线下门诊病例,路径格式：user/用户id/emr/{userRole}/uuid
     */
    PATIENT_OFFLINE_EMR(1,"user/%d/emr/%s/%s","emr"),
    /**
     * 用户意见反馈,路径格式：user/用户id/feedback/uuid
     */
    USER_FEEDBACK(2,"user/%d/feedback/%s","feedback"),

    /**
     * 医生上传的线下病例,路径格式：user/用户id/offline-case/uuid
     */
    OFFLINE_CASE(3,"user/%d/offline-case/%s","offline-case"),

    /**
     * 上传的检查单,路径格式：user/用户id/checklist/{userRole}/uuid
     */
    CHECKLIST(4,"user/%d/checklist/%s/%s","checklist"),

    /**
     * 上传的视频,路径格式：chat/{groupId}/user/{用户id}/video/{userRole}/{uuid}
     */
    VIDEO(5,"chat/%s/user/%d/video/%s/%s","video"),

    /**
     * 合作医院 - 医院后台管理端,上传医院的图片
     * 路径: user/{userId}/cooperation-hospital/{uuid}
     */
    COOPERATION_HOSPITAL(6,"user/%d/cooperation-hospital/%s","cooperation-hospital"),

    /**
     * 上传的聊天音频,路径格式：chat/{groupId}/user/{userId}/audio/{userRole}/{uuid}
     */
    AUDIO(7,"chat/%s/user/%d/audio/%s/%s","audio"),

    /**
     * 上传的聊天图片,路径格式：chat/{groupId}/user/{userId}/img/{userRole}/{uuid}
     */
    IMG(8,"chat/%s/user/%d/img/%s/%s","img"),

    /**
     * 销售端群发图片,路径格式：chat/strong-temp/user/{userId}/img/{userRole}/{uuid}
     */
    STRONG_TEMP_IMG(9,"chat/strong-temp/user/%d/img/%s/%s","mass-img"),

    /**
     * 移动医保支付，HIS方返回的对账csv文件
     */
    HIS_PAY_CSV(11, "his-pay/csv/%s/%s", "his-pay-csv"),

    /**
     * 图片量表,路径格式:user/%d/survey/%s/%s
     */
    SURVEY(13, "user/%d/survey/%s/%s", "survey"),

    /**
     * 图片量表,路径格式:user/face/%s/%s
     */
    FACE_IMG(14, "user/face/%s/%s", "face_img"),

    REFERENCE_PDF(15, "recommend/reference/%s/%s", "recommend_reference"),

    AGREEMENT_EXCEL(16, "product/agreement/excel/%s/%s", "agreement_excel"),

    QR_CORD_URL(17, "doctor/images/qrCode/new/%s", "qr-code-url"),

    LOGISTICS_QR_CORD_URL(18, "doctor/images/logistics/qrCode/%s", "logistics-qr-code-url"),
    PROJECT_ACTIVITY_SCALE(19, "user/project/activity/scale/%s", "project-activity-scale"),

    /**
     * 活动项目的机构小程序码
     */
    PROJECT_ORG_MINI_PROGRAM_CODE(20, "project/org/code/%s/%s", "project-org-mini-code"),
    ;

    private Integer value;

    private String path;

    private String uniquePath;

    FileBusinessTypeEnum(Integer value, String path, String uniquePath) {
        this.value = value;
        this.path = path;
        this.uniquePath = uniquePath;
    }

    public static FileBusinessTypeEnum getFileBusinessTypeEnum(Integer value) {
        for (FileBusinessTypeEnum paymentTypeEnum : FileBusinessTypeEnum.values()) {
            if (Objects.equals(value, paymentTypeEnum.getValue())) {
                return paymentTypeEnum;
            }
        }
        return null;
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getUniquePath() {
        return uniquePath;
    }

    public void setUniquePath(String uniquePath) {
        this.uniquePath = uniquePath;
    }
}
