package com.drstrong.health.message.tccc.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/7/6
 */
@Component
public class ImgUtil {

    @Value("${head.base.url}")
    private String headBaseUrl;

    public String getUrl(String path) {
        return headBaseUrl + path;
    }
}
