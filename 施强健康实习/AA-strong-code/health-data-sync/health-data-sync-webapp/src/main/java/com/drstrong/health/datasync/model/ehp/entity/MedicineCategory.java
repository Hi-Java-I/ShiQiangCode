package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 药品分类表
 *
 * @author guoyongxiang
 * @date 2019-06-14 20:06
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("p_medicine_category")
public class MedicineCategory implements Serializable {

    private static final long serialVersionUID = 2255253638397067204L;
    /**
     * 主键
     */
    private Long id;
    /**
     * 药品ID
     */
    private Long medicineId;
    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 展示分类ID
     */
    private Long categoryId;

    /**
     * 作废状态：0 正常 1 作废
     */
    private Integer invalid;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 乐观锁
     */
    private Integer version;
}
