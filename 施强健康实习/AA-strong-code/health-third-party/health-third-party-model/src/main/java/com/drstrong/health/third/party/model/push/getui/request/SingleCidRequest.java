package com.drstrong.health.third.party.model.push.getui.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author andy
 * @CDate 2025/5/7
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class SingleCidRequest {

    /**
     * 应用终端
     */
    private String appTerminalCode;

    /**
     * 推送用户ID
     */
    private Long ucUserId;

    /**
     * 推送用户角色
     */
    private Integer ucUserRole;

    /**
     * 推送任务组名（各推送业务场景）
     */
    private String taskGroupName;

    /**
     * 推送标题
     */
    private String title;

    /**
     * 推送内容
     */
    private String body;

    /**
     * 推送类型：0：消息推送，1：静默推送（透传）
     */
    private Integer pushType;

    /**
     * 业务相关的数据结构
     */
    private String payload;

    /**
     * 角标数量
     */
    private Integer number;
}