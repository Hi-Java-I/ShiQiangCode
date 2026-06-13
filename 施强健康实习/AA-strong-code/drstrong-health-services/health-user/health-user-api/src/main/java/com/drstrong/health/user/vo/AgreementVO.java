package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/15
 */
@Data
@ApiModel
public class AgreementVO {

    @ApiModelProperty("协议名称")
    private String templateName;

    @ApiModelProperty("协议编号")
    private String templateCode;

}
