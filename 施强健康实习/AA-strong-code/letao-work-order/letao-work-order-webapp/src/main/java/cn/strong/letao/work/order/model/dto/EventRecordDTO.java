package cn.strong.letao.work.order.model.dto;

import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.model.WorkorderInfo;
import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/8/8 14:23
 */
@Data
public class EventRecordDTO {

    /**
     * 工单
     */
    private WorkorderInfo workorderInfo;

    /**
     * 原因
     */
    private String eventReason;

    /**
     * 埋点事件类型
     */
    private BuriedPointEventType eventType;

}
