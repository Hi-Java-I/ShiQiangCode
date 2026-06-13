package com.drstrong.health.datasync.model.ehp.mongo;

import lombok.Data;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangpeng
 * @description OrderLogMongoDO
 * @since 2024/1/25
 */
@Data
@Document("order_log")
public class OrderLogMongoDO implements Serializable {
    private static final long serialVersionUID = 6535240581564752830L;

    @Id
    private ObjectId id;

    private Long orderId;

    private String content;

    private Integer beforeOrderStatus;

    private Integer afterOrderStatus;

    private String createdBy;

    private Date createdAt;

    private String changedBy;

    private Date changedAt;
}
