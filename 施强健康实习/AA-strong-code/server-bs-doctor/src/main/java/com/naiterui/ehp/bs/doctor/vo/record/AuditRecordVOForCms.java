package com.naiterui.ehp.bs.doctor.vo.record;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/13
 */
@Data
public class AuditRecordVOForCms {

    @ApiModelProperty("审核内容")
    private String auditContent;

    @ApiModelProperty("审核意见")
    private String auditStatus;

    @ApiModelProperty("审核原因")
    private String auditReason;

    @ApiModelProperty("审核人")
    private String createdBy;

    @ApiModelProperty("审核时间")
    private Date createdAt;
}
