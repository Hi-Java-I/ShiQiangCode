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
public class QueryUserInfoRequest implements Serializable {

    private static final long serialVersionUID = -7404467104113660993L;

    @ApiModelProperty(value = "用户ids")
    private List<Integer> userIds;

    @ApiModelProperty(value = "healthDoctorApp（医生端） healthAssistantApp (医助端)")
    private String terminalCode;
}
