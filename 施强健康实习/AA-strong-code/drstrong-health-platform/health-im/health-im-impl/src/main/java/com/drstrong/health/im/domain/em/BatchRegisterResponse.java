package com.drstrong.health.im.domain.em;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

/**
 * @desc 批量注册返回接收实体类
 *
 * @author xushaohua
 * @date 2021-9-29
 */
@Data
@Accessors(chain = true)
public class BatchRegisterResponse {

    /**
     * 请求路径
     */
    private String path;

    /**
     * 具体返回的每条记录结果
     */
    private List<RegisterDetailResponse> entities;

    /**
     * 失败消息在这里
     */
    private List<Map<String, Object>> data;
}
