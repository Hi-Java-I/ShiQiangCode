package cn.strong.letao.work.order.core.createEventHandler;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.enums.BaseCode;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.erp.query.model.DptLeaderInfo;
import cn.strong.erp.query.remote.api.StructureRemoteApi;
import cn.strong.letao.org.center.remote.api.OrgUserRemoteApi;
import cn.strong.letao.work.order.config.MqProperties;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.config.WorkOrderProperties;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.core.mq.HealthWorkOrderCreateNotice;
import cn.strong.letao.work.order.core.mq.dto.HealthWorkOrderCreateDto;
import cn.strong.letao.work.order.model.WorkOrderDept;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.create.AssistantCreateEventReq;
import cn.strong.letao.work.order.model.request.eventTrace.BusinessEventRecordReq;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkOrderDeptService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import cn.strong.letao.work.order.utils.DistributedLockUtil;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.user.account.common.model.CommonUserInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.logging.log4j.util.Strings;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * @author wangjie
 */
@Slf4j
@RefreshScope
public abstract class CreateEventHandler<REQ, RESP> implements WorkOrderEventHandler<REQ, RESP> {
    @Resource
    RocketMQTemplate rocketMQTemplate;
    @Resource
    WorkOrderProperties workOrderProperties;
    @DubboReference
    StructureRemoteApi structureRemoteApi;
    @Resource
    WorkOrderDeptService workOrderDeptService;
    @Resource
    OrgUserRemoteApi orgUserRemoteApi;
    @Resource
    WorkorderProcessService workorderProcessService;

    @Resource
    GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    WorkorderInfoService workorderInfoService;
    @Resource
    protected DistributedLockUtil distributedLockUtil;
    @Resource
    TransactionTemplate transactionTemplate;

    @Value("${letao.work-order.delFlag:false}")
    Boolean workOrderDelFlag;

    @Value("${letao.work-order.syncNotice:false}")
    Boolean syncNotice;

    @Resource
    HealthWorkOrderCreateNotice healthWorkOrderCreateNotice;
    @Resource
    EventRecordService eventRecordService;

    /**
     * 销售工单 创建，分配成功  异步通知施强健康
     */
    public void bdWorkOrderCreateNotice(String erpSn){
        if(StringUtils.isBlank(erpSn)){
            return;
        }
        HealthWorkOrderCreateDto dto=new HealthWorkOrderCreateDto();
        dto.setErpSnList(Collections.singletonList(erpSn));
        log.info("bdWorkOrderCreateNotice syncNotice:{}", syncNotice);
        if (BooleanUtil.isTrue(syncNotice)) {
            healthWorkOrderCreateNotice.onMessage(dto);
            return;
        }

        //投递到mq
        String destination= MqProperties.commonTopic +MqProperties.SEPARATOR+MqProperties.WORK_ORDER_CREATE_SALE_TAG;
        rocketMQTemplate.syncSend(destination,dto);
    }

    /**
     *设置工单标题-施强健康
     */
     public String getReplyTitle(String ucPatientName,Integer businessType){
        String workOrderName= BaseCode.getNameByCode(WorkOrderBusinessType.class,businessType);
        if (StringUtils.isNotBlank(ucPatientName)) {
            String rename = WorkOrderUtils.renamePatientName(ucPatientName);
            String title = String.format(workOrderProperties.getContentTemplate().getReplyTitleTemplate(), rename);
            return title+workOrderName;
        } else {
            return workOrderProperties.getContentTemplate().getNoNameReplyTitleTemplate()+workOrderName;
        }
    }

    /**
     * 创建-工单内容
     * @param content 内容
     * @return 工单内容
     */
    WorkOrderContent addWorkOrderLog(WorkOrderContent content) {
        if(content==null){
            content=new WorkOrderContent();
        }
        content.setOperateTime(new Date());
        content.setProcessorName("-");
        content.setOperateAction(OperateActionEnum.CREATE.getCode());
        content.setDetail("工单待分配");
        content.setOperateAccount("系统");
        return content;
    }

    /**
     * 工单待处理
     *
     */
    private WorkOrderContent pendingWorkOrderLog(String acceptorName) {
        WorkOrderContent workOrderContent=new WorkOrderContent();
        workOrderContent.setOperateTime(new Date());
        workOrderContent.setOperateAccount("系统");
        workOrderContent.setOperateAction(OperateActionEnum.ALLOCATE.getCode());
        workOrderContent.setProcessorName(acceptorName);
        workOrderContent.setDetail("工单待处理");
        return workOrderContent;
    }

    /**
     * 创建-工单内容
     * @param content 内容
     * @return 工单内容
     */
    public WorkOrderContent createWorkOrderLog(WorkOrderContent content,String bdName) {
        if(content==null){
            content=new WorkOrderContent();
        }
        content.setOperateTime(new Date());
        content.setProcessorName(bdName);
        content.setOperateAction(OperateActionEnum.CREATE_BD.getCode());
        content.setDetail("BD工单待处理");
        content.setOperateAccount("系统");
        return content;
    }

    /**
     * 健管创建-工单内容
     * @param content 内容
     * @return 工单内容
     */
    WorkOrderContent createAssistantWorkOrderLog(WorkOrderContent content) {
        if(content==null){
            content=new WorkOrderContent();
        }
        content.setOperateTime(new Date());
        content.setProcessorName("--");
        content.setOperateAction(OperateActionEnum.CREATE_ASSISTANCE.getCode());
        content.setDetail("工单待分配");
        content.setOperateAccount("系统");
        return content;
    }

    public void saveWorkOrderDept(WorkorderInfo info, WorkOrderBusinessType type, CommonUserInfo user, String erpSn) {
        List<DptLeaderInfo> leaders = structureRemoteApi.recursiveGetParentDepartmentLeader(erpSn);
        if (leaders == null) {
            log.error("根据erpSn获取上级部门列表失败，erpSn={}", erpSn);
            return;
        }
        List<WorkOrderDept> list = new ArrayList<>();
        for (int i = 0; i < leaders.size(); i++) {
            DptLeaderInfo leader = leaders.get(i);
            WorkOrderDept dept = new WorkOrderDept();
            dept.setWorkorderId(info.getId());
            dept.setDeptId(leader.getDptId());
            dept.setDeptName(leader.getDptName());
            dept.setContent(buildPath(i, leaders));
            dept.setBdDepart(i != 0);
            dept.setBelongUserId(user.getUserId());
            dept.setBusinessType(type.getCode());
            dept.setLeaderId(leader.getUserId());
            dept.setLeaderName(leader.getTrueName());
            list.add(dept);
        }
        if (CollectionUtils.isNotEmpty(list)) {
            workOrderDeptService.saveBatch(list);
        }
    }

    void saveWorkOrderDept(WorkorderInfo info, WorkOrderBusinessType type, Long belongUserId) {
        List<DptLeaderInfo> leaders = orgUserRemoteApi.recursiveGetParentDepartmentLeaderByUserId(belongUserId);
        if (CollectionUtils.isEmpty(leaders)) {
            log.error("根据loginName获取上级部门列表失败，userId={}", belongUserId);
            return;
        }
        List<WorkOrderDept> list = new ArrayList<>();

        for (int i = 0; i < leaders.size(); i++) {
            DptLeaderInfo leader = leaders.get(i);
            WorkOrderDept dept = new WorkOrderDept();
            dept.setWorkorderId(info.getId());
            dept.setDeptId(leader.getDptId());
            dept.setDeptName(leader.getDptName());
            dept.setContent(buildPath(i, leaders));
            dept.setBdDepart(i != 0);
            dept.setBelongUserId(belongUserId);
            dept.setBusinessType(type.getCode());
            dept.setLeaderId(leader.getUserId());
            dept.setLeaderName(leader.getTrueName());
            dept.setTenantId(info.getTenantId());
            dept.setCreatedBy(info.getCreatedBy());
            dept.setModifiedBy(info.getModifiedBy());
            list.add(dept);
        }
        if (CollectionUtils.isNotEmpty(list)) {
            workOrderDeptService.saveBatch(list);
        }
    }
    private String buildPath(int index, List<DptLeaderInfo> leaders) {
        StringBuilder path = new StringBuilder();
        for (int i = index; i < leaders.size(); i++) {
            path.append(leaders.get(i).getDptId()).append(";");
        }
        return path.toString();
    }

    /**
     * 创建医助工单
     */
    WorkorderInfo createHealthWorkOrder(Integer businessType, Integer source, String title, Integer priority, String remark,
                                               HealthExtraInfo healthExtraInfo,Long requestId){

        WorkorderInfo workorderInfo = WorkOrderUtils.createEmptyWorkOrder(0L, WorkOrderType.DA_FOLLOW.getCode(), source, businessType);
        workorderInfo.setTitle(getReplyTitle(healthExtraInfo.getUcPatientName(),businessType));
        if (Strings.isNotEmpty(title)) {
            workorderInfo.setTitle(title);
        }
        WorkOrderPriority priorityCode = BaseCode.getByCode(WorkOrderPriority.class, priority);
        workorderInfo.setPriority(priorityCode == null ? WorkOrderPriority.NORMAL.getCode() : priorityCode.getCode());
        workorderInfo.setBelongUserId(0L);
        workorderInfo.setState(WorkOrderState.TO_BE_ALLOCATE.getCode());
        workorderInfo.setRemark(remark==null ? "" : remark);
        if (requestId!=null) {
            healthExtraInfo.setRequestId(requestId);
            workorderInfo.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));
        }
        workorderInfoService.save(workorderInfo);
        log.info("工单创建成功，id={}", workorderInfo.getId());
        return workorderInfo;
    }

    /**
     * 创建医助工单
     */
    WorkorderInfo createHealthWorkOrder(AssistantCreateEventReq assistantCreateEventReq){

        WorkorderInfo workorderInfo = WorkOrderUtils.createEmptyWorkOrder(0L, WorkOrderType.DA_FOLLOW.getCode(), assistantCreateEventReq.getSource(), assistantCreateEventReq.getWorkOrderBusinessType());
        workorderInfo.setTitle(getReplyTitle(assistantCreateEventReq.getExtraInfo().getUcPatientName(),assistantCreateEventReq.getWorkOrderBusinessType()));
        if (Strings.isNotEmpty(assistantCreateEventReq.getTitle())) {
            workorderInfo.setTitle(assistantCreateEventReq.getTitle());
        }
        WorkOrderPriority priorityCode = BaseCode.getByCode(WorkOrderPriority.class, assistantCreateEventReq.getPriority());
        workorderInfo.setPriority(priorityCode == null ? WorkOrderPriority.NORMAL.getCode() : priorityCode.getCode());
        workorderInfo.setBelongUserId(0L);
        workorderInfo.setState(WorkOrderState.TO_BE_ALLOCATE.getCode());
        workorderInfo.setRemark(assistantCreateEventReq.getRemark()==null ? "" : assistantCreateEventReq.getRemark());
        //设置requestId
        assistantCreateEventReq.getExtraInfo().setRequestId(assistantCreateEventReq.getRequestId());
        workorderInfo.setExtraInfo(JsonUtils.toJSONString(assistantCreateEventReq.getExtraInfo()));
        if(assistantCreateEventReq.getBelongUserId() != null){
            workorderInfo.setBelongUserId(assistantCreateEventReq.getBelongUserId());
        }
        if(assistantCreateEventReq.getParentId() != null){
            workorderInfo.setParentId(assistantCreateEventReq.getParentId());
        }
        workorderInfoService.save(workorderInfo);
        log.info("工单创建成功，id={}", workorderInfo.getId());
        return workorderInfo;
    }

    /**
     * 保存工单流程--医助工单
     *
     * @param info       工单信息
     * @param content    工单内容
     * @param eventType  事件类型
     * @param eventState 事件状态
     */
    public void saveWorkOrderProcess(WorkorderInfo info, WorkOrderContent content,
                                                 WorkOrderEventType eventType, WorkOrderState eventState) {
        WorkorderProcess process = new WorkorderProcess();
        process.setWorkorderId(info.getId());
        process.setWorkorderType(info.getType());
        process.setProcessEventType(eventType.getCode());
        process.setProcessState(eventState.getCode());
        process.setProcessTitle(info.getTitle());
        process.setUserInfo("{}");
        process.setContent(JsonUtils.toJSONString(content));
        process.setSubState(info.getSubState());
        process.setProcessTitle(ProcessTitleConstant.ASSISTANT_COMMON_CREATE);
        workorderProcessService.save(process);
    }
    public void saveWorkOrderProcess(WorkorderInfo info, WorkOrderContent content,
                                                 WorkOrderEventType eventType, WorkOrderState eventState, String processTitle) {
        WorkorderProcess process = new WorkorderProcess();
        process.setWorkorderId(info.getId());
        process.setWorkorderType(info.getType());
        process.setProcessEventType(eventType.getCode());
        process.setProcessState(eventState.getCode());
        process.setProcessTitle(processTitle);
        process.setUserInfo("{}");
        process.setContent(JsonUtils.toJSONString(content));
        process.setSubState(info.getSubState());
        process.setProcessTitle(ProcessTitleConstant.ASSISTANT_COMMON_CREATE);
        workorderProcessService.save(process);
    }

    public void saveWorkOrderProcessBatch(List<WorkorderInfo> infoList,WorkOrderEventType eventType, WorkOrderState eventState){
        if(CollectionUtils.isEmpty(infoList)){
            return;
        }
        List<WorkorderProcess> processList=new ArrayList<>();
        infoList.forEach(info->{
            WorkorderProcess process = new WorkorderProcess();
            process.setWorkorderId(info.getId());
            process.setWorkorderType(info.getType());
            process.setProcessEventType(eventType.getCode());
            process.setProcessState(eventState.getCode());
            process.setProcessTitle(info.getTitle());
            process.setUserInfo("{}");
            process.setSubState(info.getSubState());
            if(WorkOrderState.TO_BE_ALLOCATE.getCode().equals(eventState.getCode())){
                process.setContent(JsonUtils.toJSONString(addWorkOrderLog(new WorkOrderContent())));
                process.setProcessTitle(ProcessTitleConstant.AT_REST);
            }
            if(WorkOrderState.PENDING.getCode().equals(eventState.getCode())){
                HealthExtraInfo extraInfo=JsonUtils.parseObject(info.getExtraInfo(),HealthExtraInfo.class);
                process.setContent(JsonUtils.toJSONString(pendingWorkOrderLog(extraInfo.getAcceptorName())));
                process.setProcessTitle(ProcessTitleConstant.ON_DUTY);
            }
            processList.add(process);
        });
        workorderProcessService.saveBatch(processList);
    }

    public void savePointEvent(WorkorderInfo workorderInfo, String reason) {
        BusinessEventRecordReq businessEventRecordReq = eventRecordService.initRequestParam(workorderInfo);
        businessEventRecordReq.setEventType(BuriedPointEventType.WORK_ORDER_GENERATE.getCode());
        businessEventRecordReq.setEventReason(reason);
        businessEventRecordReq.setEventTime(workorderInfo.getCreatedOn());
        eventRecordService.saveEventRecord(businessEventRecordReq);
    }
}
