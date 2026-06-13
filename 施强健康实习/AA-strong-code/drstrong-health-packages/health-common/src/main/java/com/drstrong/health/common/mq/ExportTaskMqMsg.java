package com.drstrong.health.common.mq;

import lombok.*;

/**
 * @Author: liuyi
 * @CreateTime: 2024-09-02
 * @Description: 导出任务消息体
 * @Version: 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ExportTaskMqMsg extends BaseMessage {
    /**
     * 任务id
     */
    private String taskId;
    /**
     * 业务来源
     */
    private Integer businessType;

}
