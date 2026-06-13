package com.drstrong.health.message.model.response.middleground;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/3
 */
@Data
public class OrgCountResponse extends OrgResponse {

    @ApiModelProperty(value = "组织下及其子组织下人数汇总")
    private Integer count;
}
