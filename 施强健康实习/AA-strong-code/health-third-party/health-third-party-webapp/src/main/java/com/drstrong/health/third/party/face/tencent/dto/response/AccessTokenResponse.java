package com.drstrong.health.third.party.face.tencent.dto.response;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/1 17:25
 */
@Data
public class AccessTokenResponse extends TencentResult<Void> implements Serializable {
    private static final long serialVersionUID = -4808318366892297685L;

    private String accessToken;

    private String expireTime;

    private Integer expireIn;
}
