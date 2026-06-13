package com.drstrong.health.message.model.response.middleground;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/3
 */
@Data
public class OrgResponse{

    @ApiModelProperty(value = "组织id/标签id")
    private Integer id;

    @ApiModelProperty(value = "组织名称/标签名称")
    private String orgName;
}
