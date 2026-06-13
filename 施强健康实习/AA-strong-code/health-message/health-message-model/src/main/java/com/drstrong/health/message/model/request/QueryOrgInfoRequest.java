package com.drstrong.health.message.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/3
 */
@Data
public class QueryOrgInfoRequest implements Serializable {

    private static final long serialVersionUID = 2612907449159397093L;

    @ApiModelProperty(value = "组织ids/标签ids")
    private List<Integer> orgIds;

    @ApiModelProperty(value = "healthDoctorApp（医生端） healthAssistantApp (医助端)")
    private String terminalCode;
}
