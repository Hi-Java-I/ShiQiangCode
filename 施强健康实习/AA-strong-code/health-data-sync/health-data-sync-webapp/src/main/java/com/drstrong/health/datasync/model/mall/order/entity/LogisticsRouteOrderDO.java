package com.drstrong.health.datasync.model.mall.order.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.List;

/**
 * 订单物流路由
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "logistics_route_order")
public class LogisticsRouteOrderDO {

    @Id
    private ObjectId id;

    /**
     * 订单Id
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderSn;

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
     * 物流信息
     */
    private List<OrderRouteDO> orderRoutes;
}