package com.drstrong.health.order.dao.mysql;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * 
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
@Data
@Accessors(chain = true)
@TableName("oms_order_item_virtual")
public class OrderItemVirtualDO {

    private static final long serialVersionUID=1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单商品明细表id
     */
    private Long orderItemId;

    /**
     * 下单用户id
     */
    private Long userId;

    /**
     * 有效期开始时间
     */
    private LocalDateTime orderItemStartTime;

    /**
     * 有效期结束时间
     */
    private LocalDateTime orderItemEndTime;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除：0：正常 1：删除
     */
    private Boolean delFlag;


}
