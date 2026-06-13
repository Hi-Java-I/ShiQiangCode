package com.drstrong.health.im.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author huangpeng
 * @description DrRecordRelation
 * @since 2025/8/27
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DrRecordRelation {

    private static final long serialVersionUID = 6453658207955964907L;

    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    private Long doctorId;

    private Integer agencyId;
    private Date createdAt;
    private String createdBy;
    private Date changedAt;
    private String changedBy;
    private Integer version;
}
