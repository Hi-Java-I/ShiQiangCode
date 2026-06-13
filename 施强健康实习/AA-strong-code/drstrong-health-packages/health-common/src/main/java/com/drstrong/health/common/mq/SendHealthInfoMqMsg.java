package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.wechat.TextMessageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zkp
 * @date 2022/12/07
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SendHealthInfoMqMsg extends BaseMessage {

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;


    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * bd用户中心id
     */
    private String groupId;

    private Integer agencyId;

    private TextMessageDTO message;

    @Override
    public String getSerialNumber() {
        return ucPatientId + "-" + ucDoctorId + "-" + groupId;
    }
}
