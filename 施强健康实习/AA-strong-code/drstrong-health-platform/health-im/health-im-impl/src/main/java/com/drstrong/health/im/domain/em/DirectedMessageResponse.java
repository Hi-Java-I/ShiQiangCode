package com.drstrong.health.im.domain.em;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 定向消息返回实体
 * @Author: zsy
 * @Date: 2024/11/20 19:44
 */
@Data
public class DirectedMessageResponse implements Serializable {

    private String path;

    private String uri;

    private Long timestamp;

    private String organization;

    private String application;

    private String action;

    private Map<String, String> data;

    private Integer duration;

    private String applicationName;

}
