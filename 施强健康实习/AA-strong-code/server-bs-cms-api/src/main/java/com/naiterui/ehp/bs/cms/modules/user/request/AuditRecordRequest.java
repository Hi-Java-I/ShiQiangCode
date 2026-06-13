package com.naiterui.ehp.bs.cms.modules.user.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/6
 */
@Data
public class AuditRecordRequest {

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("审核原因")
    private String auditReason;

    @ApiModelProperty("审核状态（1：审核通过，2：审核不通过）")
    private Integer auditStatus;
}
