package com.drstrong.health.message.tccc.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 通话记录更新request
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:37 2025/11/11
 * @description ：通话记录更新request
 */
@Data
@Accessors(chain = true)
public class CdrUpdateRequest {

    @ApiModelProperty("通话记录ID")
    @NotNull(message = "通话记录ID不能为空")
    private Long cdrId;

    @ApiModelProperty("tccc的sessionId")
    private String tcccSessionId;

    @ApiModelProperty("响铃时间")
    private Date tcccRingTime;

    @ApiModelProperty("接听时间")
    private Date tcccAcceptTime;
}
