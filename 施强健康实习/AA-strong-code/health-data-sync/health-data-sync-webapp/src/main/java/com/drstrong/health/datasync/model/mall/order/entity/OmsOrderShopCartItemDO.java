package com.drstrong.health.datasync.model.mall.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 用户购物车详细信息
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2023-12-20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@EqualsAndHashCode(callSuper = false)
@TableName("oms_order_shop_cart_item")
public class OmsOrderShopCartItemDO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键 id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 购物车id
     */
    private Long cartId;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * sku编码
     */
    private String skuCode;

    /**
     * 商品类型
     */
    private Integer productType;

    /**
     * 购买的商品数量
     */
    private Integer byCount;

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
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;

    /**
     * 乐观锁字段
     */
    private Integer version;
}
