package com.drstrong.health.message.entity.mongo;

import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/9/7 16:20
 */
@Document("message_ai_chat_record")
@Data
public class MessageAIChatRecord {
    private String id;

    private String uui;

    private String content;

    private Long ucUserId;

    private Integer accountType;

    private Integer aiStyle;

    private Date createAt;

    private Long createBy;

    private Date updateAt;

    private Long updateBy;

    private Integer delFlag;

    public static MessageAIChatRecord buildUserDefaultChatRecord(Long ucUserId, Integer accountType, Date beginTime) {
        MessageAIChatRecord chatRecord = new MessageAIChatRecord();
        chatRecord.setUcUserId(ucUserId);
        chatRecord.setAccountType(accountType);
        chatRecord.setCreateAt(beginTime);
        chatRecord.setUpdateAt(beginTime);
        chatRecord.setCreateBy(ucUserId);
        chatRecord.setUpdateBy(ucUserId);
        chatRecord.setDelFlag(YesNoEnum.NO.getValue());
        return chatRecord;
    }

    public static MessageAIChatRecord buildSystemDefaultChatRecord(Long ucUserId, Integer accountType) {
        MessageAIChatRecord chatRecord = new MessageAIChatRecord();
        chatRecord.setUcUserId(ucUserId);
        chatRecord.setAccountType(accountType);
        chatRecord.setCreateAt(DateUtil.date());
        chatRecord.setUpdateAt(DateUtil.date());
        chatRecord.setCreateBy(0L);
        chatRecord.setUpdateBy(0L);
        chatRecord.setDelFlag(YesNoEnum.NO.getValue());
        return chatRecord;
    }
}
