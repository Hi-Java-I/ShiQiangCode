package com.drstrong.health.file.gateway.model;

import lombok.Data;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/5/12 20:41
 */
@Data
public class FileResult {
    private boolean success;

    private String message;

    private Throwable cause;

    public static FileResult ok() {
        FileResult fileResult = new FileResult();
        fileResult.setSuccess(true);
        return fileResult;
    }

    public static FileResult fail(String message) {
        FileResult fileResult = new FileResult();
        fileResult.setSuccess(false);
        fileResult.setMessage(message);
        return fileResult;
    }
}
