package com.naiterui.ehp.bs.cms.modules.oms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <pre>
 *      订单变更日志表
 * </pre>
 *
 * @author zhouyanxin
 * @date 2019/1/11 下午11:19
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("e_order_log")
public class OrderLog extends BaseEntity implements java.io.Serializable {
    private static final long serialVersionUID = -4917432830780784310L;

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
    private Integer beforeOrderStatus;

    /**
     * 操作之后订单状态
     */
    private Integer afterOrderStatus;

}
