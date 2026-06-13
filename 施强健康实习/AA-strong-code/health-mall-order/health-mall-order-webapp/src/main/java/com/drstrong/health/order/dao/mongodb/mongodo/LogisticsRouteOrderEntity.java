package com.drstrong.health.order.dao.mongodb.mongodo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.persistence.Id;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 *    订单-物流路由
 * </pre>
 *
 * @author lsx
 * @date 2019/1/11 下午11:19
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "logistics_route_order")
public class LogisticsRouteOrderEntity {


    @Id
    private String id;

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
    private List<OrderRoute> orderRoutes;

}