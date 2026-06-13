package com.drstrong.health.datasync.constants.domain.model.supervision.constant;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2024/6/28 14:58
 */

public class SupervisionConstant implements Serializable {
    private static final long serialVersionUID = 9076836930964365700L;

    /**
     * 在线咨询
     */
    public static final String ONLINE_CONSULTATION_SERVICE_ID = "his.provinceDataUploadService";
    public static final String ONLINE_CONSULTATION_METHOD = "uploadConsultIndicators";

    /**
     * 在线复诊
     */
    public static final String ONLINE_FOLLOW_UP_SERVICE_ID = "his.provinceDataUploadService";
    public static final String ONLINE_FOLLOW_UP_METHOD = "uploadReferralIndicators";

    /**
     * 在线处方
     */
    public static final String ONLINE_PRESCRIPTION_SERVICE_ID = "his.provinceDataUploadService";
    public static final String ONLINE_PRESCRIPTION_METHOD = "uploadRecipeIndicators";

    /**
     * 在线处方核销（配送、发药、购药）信息
     */
    public static final String PROVINCE_DATA_UPLOAD_SERVICE_ID = "his.provinceDataUploadService";
    public static final String PROVINCE_DATA_UPLOAD_METHOD = "uploadRecipeVerificationIndicators";
}
