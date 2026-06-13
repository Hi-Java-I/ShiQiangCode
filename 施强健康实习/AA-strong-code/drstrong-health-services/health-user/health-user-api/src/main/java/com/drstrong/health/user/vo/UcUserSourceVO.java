package com.drstrong.health.user.vo;

import lombok.Data;

import java.io.Serializable;


@Data
public class UcUserSourceVO implements Serializable {

    private static final long serialVersionUID = 202504102123523523L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 受邀者ID
     */
    private Long inviteeId;

    /**
     * 邀请者ID
     */
    private Long inviterId;

    /**
     * 受邀者用户类型 1 患者 2 医生 3医助
     */
    private Integer inviteeAccountType;

    /**
     * 邀请者用户类型 1 患者 2 医生 3医助
     */
    private Integer inviterAccountType;

    /**
     * 来源标记 0 未知 1 解螺旋
     */
    private Integer userSource;

    /**
     * 微信场景值
     */
    private String wechatScene;

    /**
     * 备注
     */
    private String remarks;


}
