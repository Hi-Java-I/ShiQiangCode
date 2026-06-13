package com.drstrong.health.cure.entity.mongo;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

@Data
@Builder
public class HealthLog implements Serializable {

    @Id
    private String id;

    /**
     * 日志来源
     */
    private String source;

    /**
     * 服务TAG
     */
    private String tag;

    /**
     * 业务ID
     */
    private String businessId;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建人ID
     */
    private String createdById;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 存储内容对象
     */
    private Map<String,String> contentMaps;
}
