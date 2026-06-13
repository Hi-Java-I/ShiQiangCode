package com.drstrong.health.common.mq;

import lombok.Data;

import java.util.List;

/**
 * @author liping
 * @since 2022/8/22
 */
@Data
public class BatchSendMessage extends BaseMessage {

    /**
     * 销售用户中心id
     */
    private Long businessId;

    /**
     * redisKey
     */
    private String redisKey;

    /**
     * 消息内容
     */
    private String msgContent;

    /**
     * 图片路径
     */
    private String imgUrl;

    /**
     * 标识是否需要考虑发送前加入群聊：为false时用户相关字段不需要传
     */
    private boolean needJoinFlag;

    /**
     * 姓名
     */
    private String username;

    /**
     * 加入者的身份类型：0：患者  1：医生 6：bd  7：医助
     */
    private Integer joinUserIdentityType;

    /**
     * 头像
     */
    private String headUrl;

    /**
     * 群组id
     */
    private List<String> groups;

    @Override
    public String getSerialNumber() {
        return super.getSerialNumber();
    }

}
