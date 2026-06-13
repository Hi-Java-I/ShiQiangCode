package com.drstrong.health.datasync.constants.constant;

import lombok.Data;

@Data
public class HaiNanDataConstant {

    /**
     * 海南
     */
    public static final int AGENCY_ID_HAI_NAN = 1;

    /**
     * 桐庐
     */
    public static final int AGENCY_ID_TONG_LU = 2;

    /**
     * 自动结束
     */
    public static final int CONSULT_AUTO_FINISHED = 2;

    /**
     * 医生主动结束
     */
    public static final int DOCTOR_FINISHED_CONSULT = 21;

    /**
     * 医患群
     */
    public static final int DOCTOR_TO_PATIENT_GROUP = 0;

    @Data
    public static class MongoDBTemplateConstant {
        public static final String MONGO_IM_TEMPLATE = "mongoImTemplate";
        public static final String HAI_NAN_MONGO_IM_TEMPLATE = "haiNanMongoImTemplate";
        public static final String MONGO_EMR_TEMPLATE = "mongoEmrTemplate";
        public static final String HAI_NAN_MONGO_EMR_TEMPLATE = "haiNanMongoEmrTemplate";
    }
}
