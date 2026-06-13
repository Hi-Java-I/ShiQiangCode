package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/6
 */
@Data
public class AuditRecordRequest {

    /**
     * 审核通过
     */
    private static final int AUTH_STATUS_SUCCESS = 1;

    /**
     * 审核不通过
     */
    private static final int AUTH_STATUS_REJECTED = 2;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("审核原因")
    private String auditReason;

    @ApiModelProperty("审核状态（1：审核通过，2：审核不通过）")
    private Integer auditStatus;


    public boolean validate() {
        return doctorId == null || doctorId == 0 || auditStatus == null || (auditStatus == AUTH_STATUS_REJECTED && StringUtils.isBlank(auditReason));
    }

    public static boolean isSuccess(Integer auditStatus) {
        return auditStatus != null && auditStatus == AUTH_STATUS_SUCCESS;
    }
}
