package com.drstrong.health.assistant.enums;

import lombok.Getter;

/**
 * 工单操作类型
 */
@Getter
public enum WorkOrderOperateTypeEnum {

    PENDING_NO_DEAL(1, "待处理工单限定时间范围内未处理"),
    DOING_NO_DEAL(2, "处理中未工单限定时间范围内未处理"),
    DEAL(3, "处理"),
    TRANSFER(4, "转交"),
    COMPLETE(5, "完成"),
    AUTO_COMPLETE(6, "自动完成"),
    PENDING_ROLLBACK(7, "待处理回滚"),
    DOING_ROLLBACK(8, "处理中回滚");

    /**
     * 操作类型
     */
    private Integer code;

    /**
     * 描述
     */
    private String desc;

    WorkOrderOperateTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
