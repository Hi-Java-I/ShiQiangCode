package com.drstrong.health.datasync.model.mall.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "pms_sku_price_history", autoResultMap = true)
public class SkuPriceHistoryEntity implements Serializable {

    private static final long serialVersionUID = -1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * sku编码
     */
    private String skuCode;

    /**
     * 价格，单位：分
     */
    private Long salePrice;

    /**
     * 商品类型
     */
    private int skuType;
    private LocalDateTime createdAt;
    private Long createdBy;

    private LocalDateTime changedAt;
    private Long changedBy;

    private Integer version;

    private Integer delFlag;
}
