package com.naiterui.ehp.bs.recommend.bean.prescription;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description PrescriptionAuditRecordEntity
 * @since 2024/10/9
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "prescription_audit_record", autoResultMap = true)
public class PrescriptionAuditRecordEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String bussinessSn;

    private Integer auditStatus;

    private String remark;

    private Integer version;

    private Integer delFlag;

    private Long createdBy;

    private LocalDateTime createdAt;

    private Long changedBy;

    private LocalDateTime changedAt;
}
