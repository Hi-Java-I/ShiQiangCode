package com.drstrong.health.file.gateway.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/5/12 20:40
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileRequest {
    private String filePath;

    private String token;
}
