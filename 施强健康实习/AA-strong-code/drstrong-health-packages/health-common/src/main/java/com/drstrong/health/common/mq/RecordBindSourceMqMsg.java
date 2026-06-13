package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zkp
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecordBindSourceMqMsg extends BaseMessage {


    private Long ucPatientId;

    /**
     * 患者unionId
     */
    private String unionId;

    private Long ucDoctorId;

    private Integer source;

    private Integer bindType;

    private Date bindTime;

    private String remarks;

    @Override
    public String getSerialNumber() {
        return this.ucPatientId +"_"+ ucDoctorId;
    }
}
