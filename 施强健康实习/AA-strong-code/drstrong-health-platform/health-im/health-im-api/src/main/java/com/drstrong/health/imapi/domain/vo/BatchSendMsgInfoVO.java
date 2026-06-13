package com.drstrong.health.imapi.domain.vo;

import lombok.Data;

import java.util.Date;

/**
 * @author liping
 * @since 2022/9/16
 */
@Data
public class BatchSendMsgInfoVO {

    /**
     * 主键id
     */
    private Long id;

    /**
     * 发送人用户中心id
     */
    private Long ucUserId;

    /**
     * 群聊类型：1-发送到私聊，2-发送三方会话
     */
    private Integer groupType;

    /**
     * 群发类型：1-按医生群发，2-按患者群发
     */
    private Integer sendType;

    /**
     * 发送状态：0-发送中，1-已完成
     */
    private Integer sendStatus;

    /**
     * 发送信息总数
     */
    private Integer sendNum;

    /**
     * 发送成功数
     */
    private Integer successNum;

    /**
     * 联系人
     */
    private String contacts;

    /**
     * 群发内容
     */
    private String content;

    /**
     * 群发图片url
     */
    private String imgUrl;

    /**
     * 请求唯一标识
     */
    private String requestSerialNum;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

}
