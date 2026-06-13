package com.drstrong.health.datasync.constants.domain.mongo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @description: 群成员
 * @author: zzw
 * @date: 2022-11-09
 */
@Accessors(chain = true)
@Data
public class GroupMember implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     *   1 医生，0患者，6医助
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
     * 更新时间
     */
    private Date updateTime;

    /**
     * 是否被删除 0 否  1 被删除
     */
    private Boolean deleteFlag = Boolean.FALSE;

    /**
     * 是否被禁言
     */
    private Boolean blockSendFlag = Boolean.FALSE;

    /**
     * 用户非用户中心id，旧id
     * @date 2021/11/4 16:13
     */
    private Long oldUserId;

    /**
     * 群角色：1成员，2管理员，3群主
     * @date 2021/11/4 19:13
     */
    private Integer groupRole;
}
