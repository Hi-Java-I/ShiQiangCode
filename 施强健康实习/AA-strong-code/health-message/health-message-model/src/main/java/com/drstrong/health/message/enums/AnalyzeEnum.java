package com.drstrong.health.message.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/12/15 17:27
 * @ClassName: AnalyzeEnum
 * @Description : 短链接解析业务类型
 */
@AllArgsConstructor
@Getter
public enum AnalyzeEnum {

    /**
     * 短链接解析业务类型
     */

    CONSULT_RESERVATION(1, "电话咨询/视频咨询"),

    ;

    private final Integer code;

    private final String description;
}
