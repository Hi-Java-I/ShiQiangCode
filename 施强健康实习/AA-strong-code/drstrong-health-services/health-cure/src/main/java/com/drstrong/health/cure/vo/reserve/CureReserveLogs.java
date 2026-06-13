package com.drstrong.health.cure.vo.reserve;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/4/15
 */
@Data
public class CureReserveLogs {

    @ApiModelProperty(value = "操作内容")
    private String content;

    @ApiModelProperty(value = "操作人")
    private String operatedByName;

    @ApiModelProperty(value = "操作人身份")
    private String accountType;

    @ApiModelProperty(value = "操作时间")
    private String operatedAt;

    @ApiModelProperty(value = "备注")
    private String remark;

}
