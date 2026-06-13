package com.drstrong.health.message.entity.mongo;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.List;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2024/12/26 16:20
 */
@Document("message_ai_chat_record_event")
@Data
public class MessageAIChatRecordEvent {

    /**
     * mongo ID
     */
    private String id;

    /**
     * 消息id
     */
    private String msgId;

    /**
     * 消息来源 0：三方群  2：患者私聊群  9：AI知识库
     */
    private Integer msgSourceType;

    /**
     * AI风格切换记录
     */
    private List<Integer> aiStyleChanges;

    /**
     * 刷新次数
     */
    private Integer refreshCnt;

    /**
     * 0未引用,1引用
     */
    private Integer quote;

    /**
     * 账号类型
     */
    private Integer accountType;

    /**
     * 用户中心id
     */
    private Long ucUserId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 问题内容
     */
    private String question;

    /**
     * ai首次刷新内容
     */
    private String aiFirstRefreshContent;

    /**
     * 引用AI内容
     */
    private String quoteAiContent;

    /**
     * 回复内容
     */
    private List<String> answerContents;

    /**
     * AI回复时间(首次)
     */
    private Date aiReplyTime;

    /**
     * 引用AI回复时间(最后一次)
     */
    private Date quoteAiReplyTime;

    /**
     * 最终回复时间(最后一次)
     */
    private Date finalReplyTime;

    /**
     * ai版本类型（1老版本 2：新版本）
     */
    private Integer aiVersionType;

    /**
     * 问题修改记录
     */
    private List<String> modifyQuestionRecords;

    /**
     * 创建时间
     */
    private Date createAt;

    /**
     * 创建人
     */
    private Long createBy;

    /**
     * 修改时间
     */
    private Date updateAt;

    /**
     * 修改人
     */
    private Long updateBy;

    /**
     * 删除标识
     */
    private Integer delFlag;

}
