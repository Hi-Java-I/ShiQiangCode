package com.drstrong.health.datasync.constants.domain.mongo.ehp;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

@Data
public class HealthLogVO implements Serializable {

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
     * ucId
     */
    private String objectId;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 上传人类型
     */
    private Integer uploaderType;

    /**
     * 创建人ID
     */
    private String createdById;

    /**
     * 创建时间
     */
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 存储内容对象
     */
    private Map<String,String> contentMaps;
}
