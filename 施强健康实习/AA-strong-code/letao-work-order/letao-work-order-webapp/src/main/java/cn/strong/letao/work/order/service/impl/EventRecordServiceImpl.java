package cn.strong.letao.work.order.service.impl;

import cn.strong.common.base.Result;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.erp.query.model.StaffVo;
import cn.strong.letao.work.order.config.MqProperties;
import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.convert.BusinessEventRecordConvert;
import cn.strong.letao.work.order.core.remote.StaffFeignClient;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.eventTrace.BusinessEventRecordReq;
import cn.strong.letao.work.order.model.request.eventTrace.EventUser;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.spring.transaction.ActionExecuteState;
import cn.strong.spring.transaction.PostActionTransactionSynchronizationHandler;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.eventtrace.remote.api.BusinessEventRecordRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: zsy
 * @Date: 2024/8/8 14:27
 */
@Service
@Slf4j
public class EventRecordServiceImpl implements EventRecordService {
    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private PostActionTransactionSynchronizationHandler postActionTransactionSynchronizationHandler;
    @Resource
    private RocketMQTemplate rocketMQTemplate;
    @Resource
    private StaffFeignClient staffFeignClient;
    @Resource
    private BusinessEventRecordRemoteApi businessEventRecordRemoteApi;

    private static final String EVENT_TRACE_TOPIC = MqProperties.commonTopic + MqProperties.SEPARATOR + MqProperties.WORK_ORDER_EVENT_TRACE_TAG;

    @Override
    public void saveEventRecord(WorkorderInfo workorderInfo, BuriedPointEventType eventType, String reason) {
        log.info("saveEventRecord,workorder={},eventType={},reason={}", workorderInfo, eventType, reason);
        BusinessEventRecordReq businessEventRecordReq = this.initRequestParam(workorderInfo);
        businessEventRecordReq.setEventType(eventType.getCode());
        businessEventRecordReq.setEventReason(reason);
        businessEventRecordReq.setEventTime(LocalDateTime.now());
        if (!Objects.equals(workorderInfo.getBelongUserId(), 0L)) {
            businessEventRecordReq.setEventUser(workorderInfo.getBelongUserId());
        }
        List<BusinessEventRecordAddRequest> reqs = Collections.singletonList(BusinessEventRecordConvert.INSTANCE.toHealthRequest(businessEventRecordReq));
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            postActionTransactionSynchronizationHandler.addAction(() -> this.eventRecordSendMQ(reqs), ActionExecuteState.WHEN_COMMITTED);
        } else {
            this.eventRecordSendMQ(reqs);
        }
    }

    @Override
    public void saveEventRecord(BusinessEventRecordReq businessEventRecordReq) {
        log.info("saveEventRecord,businessEventRecordReq={}", businessEventRecordReq);
        if (Objects.isNull(businessEventRecordReq)) {
            return;
        }
        List<BusinessEventRecordAddRequest> reqs = Collections.singletonList(BusinessEventRecordConvert.INSTANCE.toHealthRequest(businessEventRecordReq));
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            postActionTransactionSynchronizationHandler.addAction(() -> this.eventRecordSendMQ(reqs), ActionExecuteState.WHEN_COMMITTED);
        } else {
            this.eventRecordSendMQ(reqs);
        }
    }

    @Override
    public void saveBatchEventRecord(List<WorkorderInfo> workorderInfos, BuriedPointEventType eventType, String reason) {
        log.info("saveBatchEventRecord,workorderInfos={},eventType={},reason={}", workorderInfos, eventType, reason);
        if (CollectionUtils.isEmpty(workorderInfos) || Objects.isNull(eventType)) {
            return;
        }
        workorderInfos = workorderInfoService.getByIds(CollectionUtils.convertList(workorderInfos, WorkorderInfo::getId));
        ArrayList<BusinessEventRecordReq> requests = new ArrayList<>();
        for (WorkorderInfo workorderInfo : workorderInfos) {
            BusinessEventRecordReq businessEventRecordReq = this.initRequestParam(workorderInfo);
            businessEventRecordReq.setEventType(eventType.getCode());
            businessEventRecordReq.setEventReason(reason);
            businessEventRecordReq.setEventTime(LocalDateTime.now());
            if (!Objects.equals(workorderInfo.getBelongUserId(), 0L)) {
                businessEventRecordReq.setEventUser(workorderInfo.getBelongUserId());
            }
            requests.add(businessEventRecordReq);
        }
        List<BusinessEventRecordAddRequest> reqs = BusinessEventRecordConvert.INSTANCE.toHealthRequest(requests);
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            postActionTransactionSynchronizationHandler.addAction(() -> this.eventRecordSendMQ(reqs), ActionExecuteState.WHEN_COMMITTED);
        } else {
            this.eventRecordSendMQ(reqs);
        }
    }

    @Override
    public void saveBatchEventRecord(List<BusinessEventRecordReq> businessEventRecordReqs) {
        log.info("saveBatchEventRecord,businessEventRecordReqs={}", businessEventRecordReqs);
        if (CollectionUtils.isEmpty(businessEventRecordReqs)) {
            return;
        }
        List<BusinessEventRecordAddRequest> reqs = BusinessEventRecordConvert.INSTANCE.toHealthRequest(businessEventRecordReqs);
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            postActionTransactionSynchronizationHandler.addAction(() -> this.eventRecordSendMQ(reqs), ActionExecuteState.WHEN_COMMITTED);
        } else {
            this.eventRecordSendMQ(reqs);
        }
    }

    @Override
    public BusinessEventRecordReq initRequestParam(WorkorderInfo workorderInfo) {
        BusinessEventRecordReq req = new BusinessEventRecordReq();
        req.setEventCategory(EventCategoryEnum.WORK_ORDER.getCategory());
        req.setBusinessId(workorderInfo.getId().toString());
        req.setBusinessType(workorderInfo.getBusinessType().toString());
        if (WorkOrderType.BD_REPLY.getCode().equals(workorderInfo.getType()) || WorkOrderType.AGENT.getCode().equals(workorderInfo.getType())) {
            req.setEventUserType(AccountTypeEnum.ASSISTANT.getValue());
        } else if (WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())) {
            req.setEventUserType(AccountTypeEnum.DOCTOR_ASSISTANT.getValue());
        }
        req.setEventContent(this.putExtraInfo(workorderInfo, req.getEventUserType()));
        return req;
    }

    @Override
    public List<BusinessEventRecordReq> createAutoCompleteEventRecord(List<WorkorderInfo> workorderInfos, String eventReason) {
        List<BusinessEventRecordReq> businessEventRecordReqs = new ArrayList<>();
        List<Long> ids = workorderInfos.stream().map(WorkorderInfo::getId).collect(Collectors.toList());
        List<WorkorderInfo> infos = workorderInfoService.getByIds(ids);
        for (WorkorderInfo workorderInfo : infos) {
            BusinessEventRecordReq businessEventRecordReq = this.initRequestParam(workorderInfo);
            BuriedPointEventType type = BuriedPointEventType.WORK_ORDER_AUTO_COMPLETE_EVENT;
            // 健管工单是自动完成，BD工单直接失效
            if (!WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())) {
                type = BuriedPointEventType.WORK_ORDER_INVALID_EVENT;
            }
            businessEventRecordReq.setEventType(type.getCode());
            businessEventRecordReq.setEventReason(eventReason);
            businessEventRecordReq.setEventTime(LocalDateTime.now());
            if (!Objects.equals(workorderInfo.getBelongUserId(), 0L)) {
                businessEventRecordReq.setEventUser(workorderInfo.getBelongUserId());
            }
            businessEventRecordReqs.add(businessEventRecordReq);
        }
        return businessEventRecordReqs;
    }

    private String putExtraInfo(WorkorderInfo workorderInfo, Integer userType) {
        JSONObject jsonObject = new JSONObject();
        if (Objects.isNull(workorderInfo)) {
            return WorkOrderUtils.NULL_JSON;
        }
        HealthExtraInfo healthExtraInfo = JSON.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
        jsonObject = JSONObject.parseObject(workorderInfo.getExtraInfo());
        jsonObject.put("state", workorderInfo.getState());
        jsonObject.put("subState", workorderInfo.getSubState());
        jsonObject.put("stateTag", workorderInfo.getStateTag());
        jsonObject.put("allocatedNum", workorderInfo.getAllocatedNum());
        List<EventUser> eventUsers = getEventUser(healthExtraInfo.getErpSn(), userType);
        if (Objects.nonNull(healthExtraInfo.getUcPatientId())) {
            EventUser eventUser = new EventUser();
            eventUser.setUserType(AccountTypeEnum.PATIENT.getValue());
            eventUser.setUserId(healthExtraInfo.getUcPatientId());
            eventUsers.add(eventUser);
        }
        if (Objects.nonNull(healthExtraInfo.getUcDoctorId())) {
            EventUser eventUser = new EventUser();
            eventUser.setUserType(AccountTypeEnum.DOCTOR.getValue());
            eventUser.setUserId(healthExtraInfo.getUcDoctorId());
            eventUsers.add(eventUser);
        }
        jsonObject.put("eventUser", JSONObject.toJSONString(eventUsers));
        return JSONObject.toJSONString(jsonObject);
    }

    private List<EventUser> getEventUser(String staffSn, Integer userType) {
        if (StringUtils.isBlank(staffSn) || Objects.isNull(userType)) {
            return new ArrayList<>();
        }
        Result<StaffVo> staffVoResult = null;
        try {
            staffVoResult = staffFeignClient.staffBaseInfo(staffSn);
            if (!staffVoResult.getSuccess() && Objects.isNull(staffVoResult.getData())) {
                log.error("获取erp员工信息失败,staffSn{},result:{}", staffSn, JSONObject.toJSONString(staffVoResult));
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("获取erp员工信息失败,staffSn{},result:{},exceptionMessage:{}", staffSn, JSONObject.toJSONString(staffVoResult), e.getMessage());
            return new ArrayList<>();
        }

        StaffVo staffVo = staffVoResult.getData();
        Result<List<StaffVo>> listResult = null;
        try {
            listResult = staffFeignClient.getAllLeaderByStaffNew(staffSn);
            if (!listResult.getSuccess() && CollectionUtils.isEmpty(listResult.getData())) {
                log.error("获取erp上级领导信息失败,staffSn{},result:{}", staffSn, JSONObject.toJSONString(listResult));
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("获取erp上级领导信息失败,staffSn{},result:{},exceptionMessage:{}", staffSn, JSONObject.toJSONString(listResult), e.getMessage());
            return new ArrayList<>();
        }
        List<StaffVo> staffVos = listResult.getData();
        List<EventUser> eventUsers = new ArrayList<>();
        String content = getHierarchy(staffVos);
        for (StaffVo s : staffVos) {
            EventUser eventUser = new EventUser();
            eventUser.setUserType(userType);
            eventUser.setUserId(staffVo.getUserId());
            eventUser.setUserSn(staffVo.getStaffSn());
            eventUser.setLeaderSn(s.getStaffSn());
            eventUser.setLeaderName(s.getTrueName());
            eventUser.setDptId(s.getDptId());
            eventUser.setDptName(s.getDptName());
            String str = content.substring(0, content.indexOf(","));
            content = content.substring(str.length() + 1);
            eventUser.setContent(content);
            eventUser.setJobType(s.getJobId());
            eventUser.setBdDepart(staffVo.getDptId().equals(s.getDptId()) ? 0 : 1);
            eventUsers.add(eventUser);
        }
        return eventUsers;
    }

    /**
     * 获取所有部门层级
     *
     * @param staffVos
     * @return
     */
    private String getHierarchy(List<StaffVo> staffVos) {
        StringBuilder content = new StringBuilder();
        List<Long> deps = staffVos.stream().map(StaffVo::getDptId).collect(Collectors.toList());
        Set<Long> linkDep = new LinkedHashSet<>(deps);
        for (Long dep : linkDep) {
            content.append(dep).append(",");
        }
        return content.toString();
    }

    public void eventRecordSendMQ(List<BusinessEventRecordAddRequest> reqs) {
        log.info("eventTranceMq====>request{}", JSONObject.toJSONString(reqs));
        rocketMQTemplate.asyncSend(EVENT_TRACE_TOPIC, reqs, new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {

            }

            @Override
            public void onException(Throwable throwable) {
                businessEventRecordRemoteApi.preBatchSaveBusinessEventRecord(reqs);
            }
        }, 10000);
    }

}
