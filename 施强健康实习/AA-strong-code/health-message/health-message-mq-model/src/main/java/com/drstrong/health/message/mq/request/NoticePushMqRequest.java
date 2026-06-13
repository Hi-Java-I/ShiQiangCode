package com.drstrong.health.message.mq.request;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zws
 * 医生端消息通知
 */
@Data
@Accessors(chain = true)
public class NoticePushMqRequest implements Serializable {

    private static final long serialVersionUID = -6832331351641818041L;

    /**
     * 通知来源
     */
    private String noticeDetailSource;

    /**
     * 通知推送客户端类型：0全展示 1患者 2医生 3销售 4医助
     */
    private Integer noticeDetailClientType;

    /**
     * 通知类型id
     */
    private Integer noticeTypeId;

    /**
     * 通知标题
     */
    private String noticeDetailTitle;

    /**
     * 接收人用户中心id
     */
    private List<Long> ucUserIdList;

    /**
     * 接收人类型：1患者 2医生 3销售 4医助 5合作医院
     */
    private Integer accountType;

    /**
     * 封面图片
     */
    private String noticeDetailCoverImg;

    /**
     * 公告内容
     */
    private String noticeDetailContent;

    /**
     * 通知时间
     */
    private Date noticeDetailSendTime;

    /**
     * 业务ID
     */
    private String businessId;

    /**
     * 发送人用户中心id
     */
    private Long sendUcUserId;

    /**
     * 发送人类型
     */
    private Integer sendUcUserType;

}
