package cn.strong.letao.work.order.service;


import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.eventTrace.BusinessEventRecordReq;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/8/8 14:10
 */
public interface EventRecordService {

    void saveEventRecord(WorkorderInfo workorderInfo, BuriedPointEventType eventType, String reason);

    void saveEventRecord(BusinessEventRecordReq businessEventRecordReq);


    void saveBatchEventRecord(List<BusinessEventRecordReq> businessEventRecordReqs);

    void saveBatchEventRecord(List<WorkorderInfo> workorderInfo, BuriedPointEventType eventType, String reason);

    /**
     * 初始化请求参数
     *
     * @param workorderInfo
     * @return
     */
    BusinessEventRecordReq initRequestParam(WorkorderInfo workorderInfo);

    /**
     * 自动完成事件埋点请求组装（bd工单失效，健管工单自动完成）
     * @param workorderInfos
     * @param eventReason
     * @return
     */
    List<BusinessEventRecordReq> createAutoCompleteEventRecord(List<WorkorderInfo> workorderInfos, String eventReason);

}
