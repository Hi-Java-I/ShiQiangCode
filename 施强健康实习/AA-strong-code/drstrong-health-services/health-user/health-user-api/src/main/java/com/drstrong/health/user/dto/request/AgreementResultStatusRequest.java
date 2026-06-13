package com.drstrong.health.user.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/22
 */
@Data
@ApiModel("新增用户协议结果状态入参信息")
public class AgreementResultStatusRequest {

    @ApiModelProperty(value = "用户是否同意：0默认值用户已知晓、1同意、2拒绝")
    private Integer agreementResult;

    @ApiModelProperty(value = "协议编号集合")
    private List<String> agreementCodeList;

    private Long ucUserId;

    private Integer roleId;
}
