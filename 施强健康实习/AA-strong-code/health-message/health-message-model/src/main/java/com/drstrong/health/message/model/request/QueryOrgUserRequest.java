package com.drstrong.health.message.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/3
 */
@Data
public class QueryOrgUserRequest implements Serializable {

    private static final long serialVersionUID = -62507635851471617L;

    @ApiModelProperty(value = "组织名称/标签名称/用户名称")
    private String name;

    @ApiModelProperty(value = "healthDoctorApp（医生端） healthAssistantApp (医助端)")
    private String terminalCode;
}
