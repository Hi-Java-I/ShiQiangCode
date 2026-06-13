package com.drstrong.health.imapi.domain.dto;

import lombok.Data;

/**
 * @author zzw
 * @since 2022/9/26
 */
@Data
public class PatientGroupChatIdDTO {


    /**
     * 群聊id
     */
    private String groupId;

    /**
     * 私聊群id
     */
    private String privateGroupId;

    /**
     * 导诊群id
     */
    private String guideConsultGroupId;

    /**
     * 医生私聊群id
     */
    private String doctorGroupId;


    public String getFirstNonNullValue() {
        if (groupId != null) {
            return groupId;
        } else if (privateGroupId != null) {
            return privateGroupId;
        } else if (guideConsultGroupId != null) {
            return guideConsultGroupId;
        } else if (doctorGroupId != null) {
            return doctorGroupId;
        }
        return null;
    }

}
