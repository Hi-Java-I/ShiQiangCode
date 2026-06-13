package com.drstrong.health.cure.entity;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @description: 群成员
 * @author: xushaohua
 * @date: 2021-8-16
 */
@Accessors(chain = true)
@Data
public class GroupMember implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     *   1 医生，0患者，6 bd  7 医助
     */
    private Integer identityType;

    /**
     * 环信username  即平台的用户id
     */
    private Long userId;

    /**
     * 用户姓名
     */
    private String username;

    /**
     * 头像地址
     */
    private String headUrl;

    /**
     * 加群时间
     */
    private Date joinTime = new Date();

    /**
     * 删除时间
     */
    private Date deleteTime;

    /**
     * 是否被删除 0 否  1 被删除
     */
    private Boolean deleteFlag = Boolean.FALSE;

    /**
     * 是否被禁言
     */
    private Boolean blockSendFlag = Boolean.FALSE;
}
