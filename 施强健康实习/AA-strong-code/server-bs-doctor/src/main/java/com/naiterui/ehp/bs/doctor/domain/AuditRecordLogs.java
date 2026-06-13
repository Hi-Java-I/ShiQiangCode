package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 医生审核记录表
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/12/13
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@TableName("audit_record_logs")
public class AuditRecordLogs implements Serializable {


    private static final long serialVersionUID = -6914980629264334504L;
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 审核类型（ 1：认证 2：备案）
     */
    private Integer auditType;

    /**
     * 审核内容
     */
    private String auditContent;

    /**
     * 审核状态（0：已提交，1：审核通过，2：审核不通过，3：资料已提交,4：资料审核通过，5：资料审核未通过）
     */
    private Integer auditStatus;

    /**
     * 审核原因
     */
    private String auditReason;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 是否删除 0：正常 1：删除
     */
    @TableLogic
    private Integer delFlag;

    /**
     * 备注
     */
    private String remarks;
}
