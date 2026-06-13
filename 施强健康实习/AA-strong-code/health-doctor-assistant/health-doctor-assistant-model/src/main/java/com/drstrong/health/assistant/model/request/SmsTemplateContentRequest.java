package com.drstrong.health.assistant.model.request;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2024/10/9 17:39
 */
@Data
public class SmsTemplateContentRequest implements Serializable {
    private Long parentId;
    private Integer type;
    private Integer level;
    private String templateId;
    private JSONObject templateParas;
}
