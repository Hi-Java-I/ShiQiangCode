package com.drstrong.health.message.entity.mongo;

import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.enums.YesNoEnum;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/9/7 16:23
 */
@Document("message_ai_request_log")
@Data
public class MessageAIRequestLog {
    private String id;

    private String uui;

    private String requestLog;

    private String responseLog;

    private Date createAt;

    private Long createBy;

    private Date updateAt;

    private Long updateBy;

    private Integer delFlag;

    public static MessageAIRequestLog buildDefaultRequestLog(Long ucUserId) {
        MessageAIRequestLog chatRecord = new MessageAIRequestLog();
        chatRecord.setCreateAt(DateUtil.date());
        chatRecord.setUpdateAt(DateUtil.date());
        chatRecord.setCreateBy(ucUserId);
        chatRecord.setUpdateBy(ucUserId);
        chatRecord.setDelFlag(YesNoEnum.NO.getValue());
        return chatRecord;
    }
}
