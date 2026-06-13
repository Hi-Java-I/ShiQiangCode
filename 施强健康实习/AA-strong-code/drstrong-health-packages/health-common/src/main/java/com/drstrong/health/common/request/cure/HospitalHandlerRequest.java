package com.drstrong.health.common.request.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/12/6 9:50
 */
@Data
public class HospitalHandlerRequest {
    @ApiModelProperty(value = "版本号")
    private String version;
    @ApiModelProperty(value = "调用方")
    private String requester;
    @ApiModelProperty(value = "用户名")
    private String loginName;
    @ApiModelProperty(value = "分院id")
    private String branchId;
    @ApiModelProperty(value = "ip")
    private String ipAddress;
}
