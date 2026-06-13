package com.drstrong.health.message.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;


import java.time.LocalDateTime;

@Data
@Builder
public class TcccTimeRequest {

    private Long ucUserFirst;
    private Long ucUserSecond;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss", iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime timeFrom;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss", iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime timeTo;

    /**
     * @see com.drstrong.health.common.enums.AccountTypeEnum
     */
    @ApiModelProperty(value = "发起人类型")
    private Integer callerType;

    /**
     * @see com.drstrong.health.common.enums.AccountTypeEnum
     */
    @ApiModelProperty(value = "被叫人类型")
    private Integer calleeType;
    /**
     * 通话时长s
     */
    private Long chatTime = 0L;
}
