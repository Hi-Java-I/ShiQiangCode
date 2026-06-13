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
 * @description orderSignForMqMsg
 * @since 2024/7/10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderSignForMqMsg extends BaseMessage {

    private static final long serialVersionUID = -7743979407270868657L;

    private String orderSn;

    private Integer prescriptionType;

    private List<Long> recomIdList;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date signForDate;

}
