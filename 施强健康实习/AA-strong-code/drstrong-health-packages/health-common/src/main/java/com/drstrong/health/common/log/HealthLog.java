package com.drstrong.health.common.log;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.utils.IdWorker;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * @author zkp
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthLog implements Serializable {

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
     * 操作对象 id【健康档案使用，一般为患者 id】
     */
    private String objectId;


    /**
     * 创建人
     */
    private String createdBy;


    /**
     * 操作人角色 1-患者 2-医生 3-销售 4-医生助手
     */
    private Integer uploaderType;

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





    /**
     * 获取mq消息实体
     */
    public static BaseMessage getLogBaseMqMsgInstance(HealthLog healthLog) {
        BaseMessage baseMessage = new BaseMessage();
        String content = JSONUtil.toJsonStr(healthLog);
        baseMessage.setContent(content);
        baseMessage.setMessageId(IdWorker.get32UUID());
        return baseMessage;
    }
}
