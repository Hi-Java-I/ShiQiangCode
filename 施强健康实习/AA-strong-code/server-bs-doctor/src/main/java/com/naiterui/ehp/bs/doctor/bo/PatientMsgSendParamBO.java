package com.naiterui.ehp.bs.doctor.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author gaoliangliang
 * @date 2019-07-12 17:25
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientMsgSendParamBO {

    private Long doctorId;
    private Long patientId;
    private String content;
    private Integer msgType;
    private String path;
    private Integer timeLength;
    private String extId;
    private Integer size;

    // 消息发送类型（患者端处理）
    public static class MsgType {
        public static final int TEXT = 1;
        public static final int IMAGE = 2;
        public static final int VOICE = 3;
        public static final int VIDEO = 4;
        public static final int SHORTVIDEO = 5;
        //中西药处方消息发送类型
        public static final int RECOMMEND = 6;
        //健康辅助方消息发送类型
        public static final int HEALTH_PRESCRIPTION = 16;
        
        public static final int MEDICALRECORD = 7;
        public static final int PAIDCONSULT = 8;
        public static final int PATIENTDISEASE = 9;
        public static final int SURVEY = 10;
        //随访：医生指导通知类型
        public static final int SURVEY_GUIDE = 11;
    }
}
