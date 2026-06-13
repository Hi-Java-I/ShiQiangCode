package com.drstrong.health.uaa.domain.captcha;

import lombok.Data;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

@Data
@RefreshScope
@Component
public class CaptchaConfig {
    private Integer width = 111;

    private Integer height = 36;

    private Integer codeCount = 4;

    private Integer lineCount = 150;
}
