package com.drstrong.health.cure.service.eventTrace.factory;

import com.alibaba.fastjson.JSONArray;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.enums.ReserveEntryEnum;
import com.drstrong.health.common.model.EventUser;
import com.drstrong.health.common.model.trace.cure.CureReserveActionRecordInfo;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.feign.IAdAssistantFeignClient;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Configurable;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
@Configurable
public class CureReserveActionRecordEventRecordFactory extends AbstractCureReserveEventRecordFactory implements BusinessEventRecordFactory {

    /**
     * 操作类型  add  update
     */
    private String action;

    /**
     * 更新前的对象
     */
    private CureReserveOrder beforeUpdateCureReserveInfo;

    /**
     * 最终的复诊预约单信息对象
     */
    private CureReserveOrder cureReserve;

    /**
     * 是否修改复诊日 0-未修改 1-已修改
     */
    private Integer modifyReserveDateFlag;

    /**
     * 复诊预约入口  1-处方 2-推送补充诊疗记录卡片 3-患者档案补充诊疗记录  4-复诊预约  11-复诊提醒工单-修改复诊日期
     */
    private Integer reserveEntry;

    /**
     * 操作人
     */
    private Integer role;

    private IAdAssistantFeignClient adAssistantFeignClient;

    public CureReserveActionRecordEventRecordFactory(IAdAssistantFeignClient adAssistantFeignClient, CureReserveOrder cureReserve,
                                                     Integer reserveEntry, Integer modifyReserveDateFlag, String action,
                                                     CureReserveOrder beforeUpdateCureReserveInfo, Integer role) {
        this.action = action;
        this.beforeUpdateCureReserveInfo = beforeUpdateCureReserveInfo;
        this.cureReserve = cureReserve;
        this.modifyReserveDateFlag = modifyReserveDateFlag == null ? -1 : modifyReserveDateFlag;
        this.reserveEntry = reserveEntry == null ? -1 : reserveEntry;
        this.adAssistantFeignClient = adAssistantFeignClient;
        this.role = role;
    }

    /**
     * 根据事件类型生成工单相关的埋点事件记录
     */
    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequests = new ArrayList<>();

        try {
            log.info("开始处理复诊预约单创建入口埋点, cureReserve={}", cureReserve);

            CureReserveActionRecordInfo eventContent = new CureReserveActionRecordInfo();
            eventContent.setAction(action);
            List<EventUser> eventUsers = buildCommonEventUser(cureReserve, role, adAssistantFeignClient);
            eventContent.setEventUser(JSONArray.toJSONString(eventUsers));
            eventContent.setCureReserveId(cureReserve.getId());
            eventContent.setSubmitRoleAccountType(role);
            eventContent.setModifyReserveDateFlag(modifyReserveDateFlag);
            eventContent.setReserveEntry(reserveEntry);

            ReserveEntryEnum reserveEntryEnum = ReserveEntryEnum.getByValue(reserveEntry);
            if (reserveEntryEnum != null) {
                eventContent.setReserveEntryName(cureReserve.getReserveSn());
                eventContent.setAction(reserveEntryEnum.getAction());
                eventContent.setReserveEntryEnum(reserveEntryEnum);
            }

            CureReserveActionRecordInfo.CureReserveInfo cureReserveInfo = BeanMapper.map(cureReserve, CureReserveActionRecordInfo.CureReserveInfo.class);
            cureReserveInfo.setCreatedAt(cureReserve.getCreatedAt() == null ? new Date() : cureReserve.getCreatedAt());
            eventContent.setCureReserveInfo(cureReserveInfo);

            if (beforeUpdateCureReserveInfo != null) {
                CureReserveActionRecordInfo.CureReserveInfo beforeUpdate = BeanMapper.map(beforeUpdateCureReserveInfo, CureReserveActionRecordInfo.CureReserveInfo.class);
                eventContent.setBeforeUpdateCureReserveInfo(beforeUpdate);
            }

            // 提交的角色：eventUserType  复诊预约入口：correlationId  是否修改复诊日期：remarks
            BusinessEventRecordAddRequest recordAddRequest = super.buildBaseActionRecordEventRequest(eventContent);
            recordAddRequest.setEventType(EventTraceConstant.CURE_RESERVE_TRACE_TYPE_ACTION_RECORD)
                    .setEventReason(EventTraceConstant.CURE_RESERVE_TRACE_TYPE_REASON_ACTION_ADD);
            if (!CureReserveActionRecordInfo.ACTION_ADD.equals(action)) {
                recordAddRequest.setEventReason(EventTraceConstant.CURE_RESERVE_TRACE_TYPE_REASON_ACTION_UPDATE);
            }
            businessEventRecordAddRequests.add(recordAddRequest);

        } catch (Exception e) {
            log.error("处理创建复诊预约单埋点记录异常，cureReserveId={}", cureReserve.getId(), e);
        }
        return businessEventRecordAddRequests;
    }

}
