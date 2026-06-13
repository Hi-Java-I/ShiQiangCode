package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangpeng
 * @description PharmacyGoods
 * @since 2024/2/5
 */
@Data
@Accessors(chain = true)
@TableName("p_pharmacy_goods")
public class PharmacyGoodsEntity implements Serializable {

    private static final long serialVersionUID = 1393358371165591704L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 三方药店ID
     */
    private Long pharmacyId;

    private Long productId;

    private Long skuId;

    /**
     * 三方药店商品ID
     */
    private String goodsId;

    /**
     * 三方药店商品进货价
     */
    private Long purchasePrice;

    /**
     * 三方药店商品库存数量
     */
    private Integer stockNum;

    /**
     * 状态:是否停用 0:启用。1:停用
     */
    private Integer status;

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
