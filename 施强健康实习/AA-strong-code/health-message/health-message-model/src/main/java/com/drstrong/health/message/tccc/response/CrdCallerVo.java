package com.drstrong.health.message.tccc.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/7/5
 */
@Data
public class CrdCallerVo {

    @ApiModelProperty("拨打时间")
    private String tcccStartTime;

    @ApiModelProperty("主叫方姓名")
    private String callerName;
}
