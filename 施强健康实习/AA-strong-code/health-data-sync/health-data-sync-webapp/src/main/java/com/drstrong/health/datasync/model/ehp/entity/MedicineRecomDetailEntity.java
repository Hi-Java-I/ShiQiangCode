package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 药品推荐明细表
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@TableName("medicine_recom_detail")
public class MedicineRecomDetailEntity implements Serializable {

    private static final long serialVersionUID = 3063487196479477866L;

    private Long id;
    /**
     * 互联网医院ID：0 桐庐与海南 1 海南 2桐庐
     */
    private Integer agencyId;
    /**
     * 药品推荐ID
     */
    @TableField("medicine_recom_Id")
    private Long medicineRecomId;
    /**
     * 关联药品拼音
     */
    private String relatedMedicinePinyin;
    /**
     * 关联药品名称
     */
    private String relatedMedicineName;

    private Date createdAt;

    private String createdBy;

    private Date changedAt;

    private String changedBy;

    private Integer version;

    private Integer invalid;
}
