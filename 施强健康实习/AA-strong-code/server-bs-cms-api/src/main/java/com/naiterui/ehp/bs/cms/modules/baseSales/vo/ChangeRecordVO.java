package com.naiterui.ehp.bs.cms.modules.baseSales.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2023/2/13
 */
@Data
public class ChangeRecordVO {

    @ApiModelProperty(value = "变更时间")
    private String changeDate;

    @ApiModelProperty(value = "变更详情")
    private String changeDetail;

    @ApiModelProperty(value = "变更原因")
    private String changeCause;

    @ApiModelProperty(value = "变更类型")
    private String changeType;

    @ApiModelProperty(value = "变更操作人")
    private String changeOperator;

}
