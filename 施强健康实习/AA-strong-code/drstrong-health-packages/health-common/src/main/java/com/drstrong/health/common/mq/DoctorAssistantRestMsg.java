package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 医生助手休息msg
 *
 * @Author ：leonis wu
 * @Date ： Created in 14:50 2024/8/28
 * @Description：医生助手休息msg
 * @Modified By：
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorAssistantRestMsg extends BaseMessage {

    /**
     * 医助ucUserId
     */
    private Long userId;

    /**
     * 操作类型 1-休息 2-开启自动休息 3-关闭自动休息
     */
    private Integer type;
}
