package com.drstrong.health.assistant.bo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 工单回滚信息BO
 *
 * @Author ：leonis wu
 * @Date ： Created in 10:41 2024/8/29
 * @Description：工单回滚信息BO
 * @Modified By：
 */
@Data
@Accessors(chain = true)
public class WorkOrderRollBackInfoBO {

    /**
     * 工单id
     */
    private Long workOrderId;

    /**
     * 回滚时间 单位秒
     */
    private Date rollbackTime;

    /**
     * 群组id
     */
    private String groupId;

    /**
     * 临近回滚延迟消息发送时间
     */
    private Date sendTime;

}
