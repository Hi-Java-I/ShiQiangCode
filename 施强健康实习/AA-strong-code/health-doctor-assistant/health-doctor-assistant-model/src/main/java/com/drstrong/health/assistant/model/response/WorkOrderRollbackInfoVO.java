package com.drstrong.health.assistant.model.response;

import lombok.Data;
import lombok.experimental.Accessors;
import org.checkerframework.checker.units.qual.C;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工单回滚信息response
 *
 * @Author ：leonis wu
 * @Date ： Created in 09:44 2024/8/24
 * @Description：工单回滚信息response
 * @Modified By：
 */
@Data
@Accessors(chain = true)
public class WorkOrderRollbackInfoVO {

    /**
     * 工单信息列表
     */
    List<WorkOrderInfo> workOrderInfoList;

    /**
     * 配置临回滚倒计时时间 单位秒
     */
    private Integer rollbackTimeOut;

    /**
     * 配置回滚倒计时时间 单位秒
     */
    private Integer rollbackTime;

    @Data
    @Accessors(chain = true)
    public static class WorkOrderInfo {
        /**
         * 工单id
         */
        private Long workOrderId;

        /**
         * 回滚时间 单位秒
         */
        private Integer rollbackTime;

        /**
         * 医患群组id
         */
        private String groupId;

    }
}
