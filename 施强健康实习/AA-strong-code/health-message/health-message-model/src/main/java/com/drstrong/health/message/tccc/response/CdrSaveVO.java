package com.drstrong.health.message.tccc.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lx
 * @date 2023/2/1 10:31
 */
@Data
@ApiModel("通话前保存通话业务信息响应VO")
public class CdrSaveVO {
    @ApiModelProperty("客户端唤起小程序通话路径")
    private String path;
}
