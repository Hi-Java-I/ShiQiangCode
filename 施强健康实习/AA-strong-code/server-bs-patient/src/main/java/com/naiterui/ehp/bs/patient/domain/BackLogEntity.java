package com.naiterui.ehp.bs.patient.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.common.enums.DelFlagEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description BackLogEntity
 * @since 2025/8/1
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@TableName("patient_backlog")
public class BackLogEntity implements Serializable {
    private static final long serialVersionUID = -1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long ucOwnerId;

    private Integer businessType;

    private Integer backlogStatus;

    private String businessId;

    private Long patientProfileId;

    private String backlogTitle;

    private String backlogContent;

    private String remark;

    @Builder.Default
    private LocalDateTime completeTime = LocalDateTime.now();

    @Builder.Default
    private LocalDateTime expiredTime = LocalDateTime.now();

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Builder.Default
    private Long createdBy = 0L;

    @Builder.Default
    private LocalDateTime changedAt = LocalDateTime.now();

    @Builder.Default
    private Long changedBy = 0L;

    @Builder.Default
    private Integer delFlag = DelFlagEnum.NO.getValue();

    @Builder.Default
    private Integer version = 0;
}
