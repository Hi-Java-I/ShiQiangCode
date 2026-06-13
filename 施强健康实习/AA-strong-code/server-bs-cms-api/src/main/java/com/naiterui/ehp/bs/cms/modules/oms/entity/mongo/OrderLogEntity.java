package com.naiterui.ehp.bs.cms.modules.oms.entity.mongo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.persistence.Id;
import java.util.Date;

/**
 * <pre>
 *    订单流水表
 * </pre>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "order_log")
public class OrderLogEntity {

    @Id
    private String id;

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

}
