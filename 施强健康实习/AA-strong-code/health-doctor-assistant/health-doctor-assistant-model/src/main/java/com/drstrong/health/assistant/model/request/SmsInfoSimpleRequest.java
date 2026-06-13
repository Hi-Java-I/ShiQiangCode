package com.drstrong.health.assistant.model.request;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Auther: yaofeng
 * @Date: 2024/10/24 16:40
 * @Description:
 */
@Data
public class SmsInfoSimpleRequest implements Serializable {

    /**
     * 短信id列表
     */
    private List<Long> ids;

}
