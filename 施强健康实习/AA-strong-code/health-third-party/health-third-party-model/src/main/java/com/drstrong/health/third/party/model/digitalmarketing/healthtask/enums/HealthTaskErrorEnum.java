package com.drstrong.health.third.party.model.digitalmarketing.healthtask.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/3/25 11:43
 * @ClassName: HealthTaskErrorEnum
 * @Description : 施强健康提供三方接口错误码枚举
 */
@AllArgsConstructor
@Getter
public enum HealthTaskErrorEnum {

    /**
     * 施强健康提供三方接口错误码枚举
     */
    INVALID_SIGNATURE(401, "INVALID_SIGNATURE", "签名错误", "检查时间戳、参数排序、密钥"),

    INVALID_NONCE(402, "INVALID_NONCE", "Nonce重复或格式错误", "生成新的Nonce"),

    TIMESTAMP_EXPIRED(403, "TIMESTAMP_EXPIRED", "时间戳超过5分钟", "同步客户端时间"),

    TOO_MANY_REQUESTS(404, "TOO_MANY_REQUESTS", "请求频率超限", "降低调用频率"),

    ;

    /**
     * HTTP状态码
     */
    private Integer httpCode;

    /**
     * 错误码
     */
    private String errorCode;

    /**
     * 错误说明
     */
    private String errorMessage;

    /**
     * 解决说明
     */
    private String solutionMessage;
}
