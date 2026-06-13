package com.drstrong.health.cure.service.eventTrace.factory;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.feign.IAdAssistantFeignClient;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.model.event.content.CureReserveEventContent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Configurable;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/9/10 14:50
 */
@Slf4j
@Configurable
public class CureReserveModifyEventRecordFactory extends AbstractCureReserveEventRecordFactory implements BusinessEventRecordFactory {

    private CureReserveOrder beforeCureReserve;

    private CureReserveOrder finalCureReserve;

    private Integer role;

    private IAdAssistantFeignClient adAssistantFeignClient;

    public CureReserveModifyEventRecordFactory(CureReserveOrder beforeCureReserve, CureReserveOrder finalCureReserve, Integer role, IAdAssistantFeignClient adAssistantFeignClient) {
        this.beforeCureReserve = beforeCureReserve;
        this.finalCureReserve = finalCureReserve;
        this.role = role != null ? role : finalCureReserve.getCreatedAccountType();
        this.adAssistantFeignClient = adAssistantFeignClient;
    }

    /**
     * 根据事件类型生成工单相关的埋点事件记录
     */
    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequests = new ArrayList<>();

        try {
            log.info("开始处理复诊预约单修改埋点, finalCureReserve={}", finalCureReserve);

            CureReserveEventContent eventContent = super.buildCureReserveEventContent(beforeCureReserve, finalCureReserve, role, adAssistantFeignClient);
            BusinessEventRecordAddRequest recordAddRequest = super.buildBaseEventRequest(eventContent, role);
            recordAddRequest.setEventType(EventTraceConstant.CURE_RESERVE_TRACE_TYPE_MODIFY)
                    .setEventReason(EventTraceConstant.CURE_RESERVE_TRACE_REASON_MODIFY);
            businessEventRecordAddRequests.add(recordAddRequest);

        } catch (Exception e) {
            log.error("处理复诊预约单修改处理异常，cureReserveId={}", finalCureReserve.getId(), e);
        }
        return businessEventRecordAddRequests;
    }

}
