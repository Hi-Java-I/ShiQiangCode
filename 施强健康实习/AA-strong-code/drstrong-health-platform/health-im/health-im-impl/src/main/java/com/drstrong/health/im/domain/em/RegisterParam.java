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
public class RegisterParam {

    /**
     * 参数
     */
    private String param;

    /**
     * 个数
     */
    private Integer number;
}
