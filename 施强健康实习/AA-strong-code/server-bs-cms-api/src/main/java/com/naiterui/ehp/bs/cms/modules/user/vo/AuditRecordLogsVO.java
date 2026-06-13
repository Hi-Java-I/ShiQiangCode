package com.naiterui.ehp.bs.cms.modules.user.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


/**
 * 医生审核记录日志
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/5
 */
@Data
public class AuditRecordLogsVO implements Serializable {

    private static final long serialVersionUID = -4236804449729900067L;

    @ApiModelProperty("审核内容")
    private String auditContent;

    @ApiModelProperty("审核意见")
    private String auditStatus;

    @ApiModelProperty("审核原因")
    private String auditReason;

    @ApiModelProperty("审核人")
    private String createdBy;

    @ApiModelProperty("审核时间")
    private String createdAt;
}
