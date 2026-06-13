package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SignForAssistantCreateMqMsg extends CommonCreateWorkOrderMqMsg {

    private static final long serialVersionUID = -1612147867197586841L;

    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date signForDate;

    private String orderSn;

    private List<String> serialNumberList;

}
