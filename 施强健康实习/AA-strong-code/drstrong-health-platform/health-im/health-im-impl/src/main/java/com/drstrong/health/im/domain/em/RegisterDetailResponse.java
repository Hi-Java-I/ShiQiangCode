package com.drstrong.health.im.domain.em;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @desc 批量注册返回接收实体类
 *
 * @author xushaohua
 * @date 2021-9-29
 */
@Data
@Accessors(chain = true)
public class RegisterDetailResponse {

    /**
     * 用户id
     */
    private String username;

    /**
     * 是否激活
     */
    private Boolean activated;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * uuid
     */
    //private String uuid;

    /**
     * 类型
     */
    //private String type;

    /**
     * 创建时间戳
     */
    ///private Long created;

    /**
     * 修改时间戳
     */
    //private String modified;

}
