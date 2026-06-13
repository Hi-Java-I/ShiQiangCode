package com.drstrong.health.message.ai;

import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/6/26
 */
@Data
public class AIResponse {

    private String result;

    private Long ddl;

    private String question;

    private Boolean answer;
}
