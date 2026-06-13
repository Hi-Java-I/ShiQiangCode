package com.drstrong.health.assistant.model.response;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 坐班自动休息，工单自动回滚response
 *
 * @Author ：leonis wu
 * @Date ： Created in 09:31 2024/8/24
 * @Description： 坐班自动休息，工单自动回滚response
 * @Modified By：
 */
@Data
@Accessors(chain = true)
public class AutoChangeStatusVO {
    /**
     * 状态变更结果
     */
    private Boolean changeFlag;

    /**
     * 如果自动变更失败显示下次变更触发时间 单位秒
     */
    private Integer changeTime;

    /**
     * 如果是变更坐班（接收）到坐班（拒收）失败，则显示当前拒收数
     */
    private Long currentRejectNum;

}
