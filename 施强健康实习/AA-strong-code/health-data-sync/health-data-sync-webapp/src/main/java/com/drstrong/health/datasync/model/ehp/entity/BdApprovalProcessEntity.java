package com.drstrong.health.datasync.model.ehp.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author liuqiuyi
 * @date 2025/6/30 21:44
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BdApprovalProcessEntity {
    private Long id;                // 主键
    private Integer approveStatus;  // 审批状态（0:审批中，1:成功，2:失败）
    private String startErpId;      // 发起人BD erpID
    private String oldErpId;        // 被换绑人 erpID
    private String newErpId;        // 换绑人 erpID
    private String businessType;    // 业务类型
    private String doctorId;        // 关联医生ID（逗号分割）
    private Long workflowId;        // 工作流ID
    private Date createdAt;         // 创建时间
    private Date changedAt;         // 更新时间
    private Long createdBy;         // 创建人
    private Long changedBy;         // 修改人
    private Integer deleteFlag;     // 删除标记（0:未删除，1:已删除）
}
