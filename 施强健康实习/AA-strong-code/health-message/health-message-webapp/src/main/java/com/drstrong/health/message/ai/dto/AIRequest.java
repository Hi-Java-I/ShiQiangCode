package com.drstrong.health.message.ai.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/6/26
 */
@Data
@Slf4j
@NoArgsConstructor
public class AIRequest {
    private Long ucUserId;

    private String uui;

    private String url;

    private Map<String,Object> params;
}
