package com.naiterui.ehp.bs.cms.modules.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <pre>
 *      售后订单变更日志表
 * </pre>
 *
 */
@Data
@Builder
@EqualsAndHashCode(callSuper = false)
@TableName("e_postsale_order_log")
public class PostSaleLog extends BaseEntity implements java.io.Serializable {

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 操作内容
     */
    private String content;

    /**
     * 操作之前订单状态
     */
    private String beforeOrderStatus;

    /**
     * 操作之后订单状态
     */
    private Integer afterOrderStatus;

}
