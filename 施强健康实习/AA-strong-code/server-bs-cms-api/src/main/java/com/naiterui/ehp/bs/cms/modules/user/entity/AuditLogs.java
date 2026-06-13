package com.naiterui.ehp.bs.cms.modules.user.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;
import com.naiterui.ehp.bs.cms.common.json.Dict;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 认证记录表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dr_audit_logs")
public class AuditLogs extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 4636121448865340130L;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 状态
     */
    @Dict(type = "doctor_status")
    private Integer status;

    /**
     * 审核失败原因
     */
    private String failureReason;

}