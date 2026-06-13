package com.drstrong.health.im.domain.vo;

import lombok.Data;

/**
 * 获取环信管理员权限vo
 */
@Data
public class EmTokenVo {
    /**
     * 当前 App 的 UUID 值
     */
    private String application;
    /**
     * 有效的token字符串
     */
    private String access_token;
    /**
     * token 有效时间，以秒为单位，在有效期内不需要重复获取
     */
    private Long expires_in;
}
