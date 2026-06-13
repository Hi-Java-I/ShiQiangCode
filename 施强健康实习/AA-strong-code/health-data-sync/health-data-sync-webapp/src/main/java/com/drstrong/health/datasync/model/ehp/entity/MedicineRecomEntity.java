package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 药品推荐表
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@TableName("medicine_recom")
public class MedicineRecomEntity implements Serializable {

    private static final long serialVersionUID = -3295205149297428192L;

    private Long id;
    /**
     * 互联网医院ID：0 桐庐与海南 1 海南 2桐庐
     */
    private Integer agencyId;
    /**
     * 内部药品skuId
     */
    private Long innerMedicineId;

    private Date createdAt;

    private String createdBy;

    private Date changedAt;

    private String changedBy;

    private Integer version;

    private Integer invalid;
}
