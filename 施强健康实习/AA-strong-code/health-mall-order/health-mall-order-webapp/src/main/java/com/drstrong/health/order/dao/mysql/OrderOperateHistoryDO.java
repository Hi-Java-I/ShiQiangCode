package com.drstrong.health.order.dao.mysql;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * 订单历史操作记录表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
@Data
@Accessors(chain = true)
@TableName("oms_order_operate_history")
public class OrderOperateHistoryDO {

    private static final long serialVersionUID=1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单类型
     *
     * {@link OrderTypeEnum}
     */
    private Integer orderType;

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 操作人：0：用户；2：系统；3：后台管理员
     */
    private Integer operateType;

    /**
     * 操作人id，系统操作则为0
     */
    private Long operateUserId;

    /**
     * 操作内容
     */
    private String content;

    /**
     * 操作之前订单主状态
     */
    private Integer beforeOrderStatus;

    /**
     * 操作之前订单子状态
     */
    private Integer beforeOrderSubStatus;

    /**
     * 操作之后订单主状态
     */
    private Integer afterOrderStatus;

    /**
     * 操作之后订单子状态
     */
    private Integer afterOrderSubStatus;

    /**
     * 备注
     */
    private String remark;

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
     * 是否删除：0正常；1删除
     */
    private Boolean delFlag;


}
