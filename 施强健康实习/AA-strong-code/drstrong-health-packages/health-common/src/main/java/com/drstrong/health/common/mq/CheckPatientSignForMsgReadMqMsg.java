package com.drstrong.health.common.mq;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author huangpeng
 * @description CheckPatientSignForMsgReadMqMsg
 * @since 2024/7/3
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CheckPatientSignForMsgReadMqMsg extends BaseMessage {

    private String groupId;

    private Long ucPatientId;

    private Long ucDoctorId;

    private String orderSn;

    private List<String> serialNumberList;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date signForDate;

    private String msgId;

    private String smsMsgId;
}
