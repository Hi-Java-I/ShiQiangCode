package com.naiterui.ehp.bs.cms.modules.oms.feign.support;

import lombok.Data;

import java.io.Serializable;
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
    private String createdAt;

    /**
     * 存储内容对象
     */
    private Map<String,String> contentMaps;
}

