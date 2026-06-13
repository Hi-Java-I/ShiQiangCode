package com.drstrong.health.third.party.model.letao.response;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/19 14:44
 */
@Data
public class LetaoUserInfoResponse implements Serializable {
    private Long userId;

    private Long huihuiUserId;

    private String username;

    private String loginName;

    private Integer deviceType;

    private Integer platform;
}
