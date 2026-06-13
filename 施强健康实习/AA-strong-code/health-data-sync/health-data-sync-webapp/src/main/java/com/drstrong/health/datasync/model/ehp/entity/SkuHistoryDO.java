package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhoupeipei
 * @date 2019-05-17 14:41
 * @since 1.0.0
 */
@Data
@TableName("p_sku_history")
public class SkuHistoryDO implements Serializable {
    private static final long serialVersionUID = 4861315665119992447L;
    /**
     * 主键
     */
    private Long id;

    private Long skuId;

    /**
     * 售价(分)
     */
    private Integer salePrice;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 乐观锁
     */
    private Integer version;
}
