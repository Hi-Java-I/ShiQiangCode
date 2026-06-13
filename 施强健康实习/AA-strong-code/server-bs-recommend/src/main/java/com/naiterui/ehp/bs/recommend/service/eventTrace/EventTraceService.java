package com.naiterui.ehp.bs.recommend.service.eventTrace;

import com.drstrong.health.eventtrace.model.event.content.PrescriptionActionEventContent;
import com.drstrong.health.eventtrace.model.event.response.BusinessEventRecordResponse;

import java.util.List;

public interface EventTraceService {

    void prescriptionActionRecord(PrescriptionActionEventContent actionEventContent);

    /**
     * 发送开方埋点mq
     *
     * @param actionEventContent
     */
    void sendPrescriptionActionRecordMq(Long ucDoctorId, PrescriptionActionEventContent actionEventContent);


    /**
     * 查询处方埋点信息
     *
     * @param lastParentInstanceSn
     * @return
     */
    BusinessEventRecordResponse queryLastPrescriptionAction(String lastParentInstanceSn);

    /**
     * 埋点数据修复
     * @param parentSns
     */
    void prescriptionActionRecordRepairData(List<String> parentSns);

    /**
     * 虚拟推荐方埋点数据修复
     *
     * @param actionEventContent
     */
    void prescriptionActionRecordRepairVirtualCombinationData(PrescriptionActionEventContent actionEventContent);
}
