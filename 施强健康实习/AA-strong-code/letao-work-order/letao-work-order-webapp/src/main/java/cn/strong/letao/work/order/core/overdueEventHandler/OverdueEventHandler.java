package cn.strong.letao.work.order.core.overdueEventHandler;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.base.Result;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.msg.center.constants.MsgStatusEnum;
import cn.strong.letao.user.center.model.response.ErpRoleResponse;
import cn.strong.letao.user.center.remote.api.ErpRemoteApi;
import cn.strong.letao.work.order.component.CreateAgencyEvent;
import cn.strong.letao.work.order.component.Params;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.config.WorkOrderProperties;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.constants.health.IsCommunicateEnum;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.core.remote.HealthDoctorAssistantClient;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.dto.ToBePayDealDto;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.health.WorkOrderFollowupProcessTitleVO;
import cn.strong.letao.work.order.model.request.health.WorkOrderFromBdToDaRequest;
import cn.strong.letao.work.order.model.request.overdue.OverdueEventReq;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import cn.strong.letao.work.order.utils.TimeUtil;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.user.account.common.model.CommonUserInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.text.MessageFormat;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

@Api("过期事件")
@Component
@RefreshScope
@Slf4j
public class OverdueEventHandler implements WorkOrderEventHandler<OverdueEventReq,Object> {

    private static final List<Integer> COMMON_OVERDUE_BUSINESS_TYPES = Arrays.asList(WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD.getCode(), WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode(),
            WorkOrderBusinessType.WAIT_RECEIVE.getCode(), WorkOrderBusinessType.RENEWAL_APPLICATION.getCode());
    @Resource
    TaskInfoDao taskInfoDao;
    @Resource
    WorkorderInfoService workorderInfoService;
    @Resource
    GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    WorkOrderProperties workOrderProperties;
    @Resource
    WorkorderProcessService workorderProcessService;
    @Resource
    UserSelectFacade userSelectFacade;
    @DubboReference
    protected ErpRemoteApi erpRemoteApi;
    @Resource
    ApplicationEventPublisher applicationEventPublisher;
    @Resource
    HealthDoctorAssistantClient healthDoctorAssistantClient;
    @Resource
    OverdueCommonEventHandler overdueCommonEventHandler;
    @Resource
    EventRecordService eventRecordService;

    @Resource
    private ThreadPoolExecutor dtpExecutor1;

    @Value("${letao.work-order.delFlag:false}")
    Boolean workOrderDelFlag;

    @Value("${da.work.order.toBePay.switch:false}")
    Boolean toBePaySwitch;

    @Override
    public OverdueEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,OverdueEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<OverdueEventReq, Object> event) {
        checkParam(event);

        //查询工单业务类型
        Set<Integer> businessType=new HashSet<>();
//        businessType.add(WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode());
        businessType.add(WorkOrderBusinessType.WAIT_RECEIVE.getCode());
        businessType.add(WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD.getCode());

        if (!BooleanUtil.isTrue(workOrderDelFlag)) {
            businessType.add(WorkOrderBusinessType.BUILD_RECORD.getCode());
//            businessType.add(WorkOrderBusinessType.REMINDER.getCode());
            businessType.add(WorkOrderBusinessType.RESERVE_MEDICAL_RECORD.getCode());
            businessType.add(WorkOrderBusinessType.RESERVE_NOT_COMPLETED.getCode());
        }

        //查询过期工单列表--私聊
        List<WorkorderInfo> workorderInfoList=workorderInfoService.queryOverdueList(businessType);
        if(CollectionUtils.isEmpty(workorderInfoList)){
            return;
        }

        handlerOverDue(workorderInfoList);
    }

    public void handlerOverDue(List<WorkorderInfo> workorderInfoList) {
        if(CollectionUtils.isEmpty(workorderInfoList)){
            return;
        }
        //修改工单状态-子状态已过期
        updateWorkOrderState(workorderInfoList);
        //保存工单流程
        saveWorkOrderProcess(workorderInfoList);
        //消息代办--修改状态
        globalCommonEventHandler.sendMessageUpdateStatusBatch(workorderInfoList, MsgStatusEnum.EXPIRED.getCode());
        //生成健管工单
        createHealthManageWorkOrderBatch(workorderInfoList);
        //生成bd管理工单--私聊才会生成
        createBdManagerWorkOrderBatch(workorderInfoList);
    }

    private void createBdManagerWorkOrderBatch(List<WorkorderInfo> workorderInfoList) {
        //过滤出--私聊工单
        List<WorkorderInfo> infoList=workorderInfoList.stream().filter(
                e-> e.getBusinessType().equals(WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode())).collect(Collectors.toList());

        if(CollectionUtils.isEmpty(infoList)){
            return;
        }
        infoList.forEach(this::createBdManagerWorkOrder);
    }

    private void createBdManagerWorkOrder(WorkorderInfo workorderInfo) {

        CommonUserInfo belongUser = userSelectFacade.selectUserInfoById(workorderInfo.getBelongUserId());
        //如果没有回复工单的所属者是BD管理，则不需要生成抄送工单
        if (isBdManager(belongUser)) {
            log.info("[workOrderId={},belongUserId={}]，回复工单的所属者是BD管理，不需要生成抄送工单", workorderInfo.getId(), workorderInfo.getBelongUserId());
            return ;
        }
        CommonUserInfo leader = userSelectFacade.getLeader(belongUser);
        if (leader == null) {
            log.info("[workOrderId={},belongUserId={}]，没有找到直属领导，不需要生成抄送工单", workorderInfo.getId(), workorderInfo.getBelongUserId());
            return ;
        }
        log.info("[workOrderId={},belongUserId={}]，找到直属领导[userId={},lekeNo={},username={}]，开始生成抄送工单", workorderInfo.getId(), workorderInfo.getBelongUserId(), leader.getUserId(), leader.getLoginName(), leader.getUsername());

        WorkorderInfo info = WorkOrderUtils.createEmptyWorkOrder(workorderInfo.getId(), WorkOrderType.BD_MANAGER_CC.getRelateType(), WorkOrderSource.SYSTEM.getCode(), workorderInfo.getBusinessType());
        info.setExtraInfo(workorderInfo.getExtraInfo());
        HealthExtraInfo extraInfo=JsonUtils.parseObject(info.getExtraInfo(), HealthExtraInfo.class);
        // 设置工单标题
        String titleTemplate = workOrderProperties.getContentTemplate().getCcTitleTemplate();
        String bdName = extraInfo.getUcBDName();
        if (!Strings.isNullOrEmpty(bdName)) {
            info.setTitle(String.format(titleTemplate, bdName));
        } else {
            info.setTitle(workOrderProperties.getContentTemplate().getNoNameCcTitleTemplate());
        }
        info.setState(WorkOrderState.PENDING.getCode());
        info.setType(WorkOrderType.BD_MANAGER_CC.getCode());
        info.setPriority(workOrderProperties.getBdManagerCcPriority().getCode());
        info.setSource(WorkOrderSource.SYSTEM.getCode());
        info.setBelongUserId(leader.getUserId());
        info.setBusinessType(workorderInfo.getBusinessType());
        workorderInfoService.save(info);

        String sessionId = extraInfo.getAssistantPatientGroupId()==null?"":extraInfo.getAssistantPatientGroupId();
        String ucPatientName =extraInfo.getUcPatientName()==null?"":extraInfo.getUcPatientName();
        //超过没有回复(15分钟)s
        long expireTime = 15 * 60L;
        // 生成 BD回复工单 消息待办
        CreateAgencyEvent createAgencyEvent = new CreateAgencyEvent(info)
                .setWorkOrderId(info.getId())
                .setUserIds(leader.getUserId())
                .setAgencyType(WorkOrderAgencyContent.BD_MANAGER_COPY.getCode())
                .setParams(
                        Params.create()
                                .setUsername(ucPatientName)
                                .setExpiretime(TimeUtil.getText(expireTime))
                                .setSessionId(sessionId)
                                .getParamMap()
                );
        applicationEventPublisher.publishEvent(createAgencyEvent);
    }


    private boolean isBdManager(CommonUserInfo userInfo) {
        Result<ErpRoleResponse> response = erpRemoteApi.getErpRoleByLoginName(userInfo.getLoginName());
        if (Boolean.TRUE.equals(response.getSuccess()) && response.getData() != null) {
            ErpRoleResponse erpRoleResponse = response.getData();
            return erpRoleResponse.getRoleCode() == PrivateChatWorkOrderRole.BD_MANAGER.getLetaoUserRoleCode();
        }
        return false;
    }

    private void saveWorkOrderProcess(List<WorkorderInfo> workorderInfoList) {
        List<WorkorderProcess> processList=new ArrayList<>();
        workorderInfoList.forEach(info->{
            String bdName=JsonUtils.parseObject(info.getExtraInfo(),HealthExtraInfo.class).getUcBDName();
            WorkOrderContent workOrderContent=overdueCommonEventHandler.overdueWorkOrderLog(null,bdName);
            WorkorderProcess process=globalCommonEventHandler.packageWorkOrderProcess(info,
                    workOrderContent,WorkOrderEventType.OVERDUE_EVENT.getCode(),info.getState(),info.getSubState());
            process.setProcessTitle(getProcessTitle(info));
            processList.add(process);
        });
        workorderProcessService.saveBatch(processList);
    }

    private String getProcessTitle(WorkorderInfo info) {
        if (WorkOrderBusinessType.TO_BE_PAY.getCode().equals(info.getBusinessType())) {
            return ProcessTitleConstant.BD_TO_BE_PAY_BD_OVERDUE;
        } else if (WorkOrderBusinessType.RENEWAL_APPLICATION.getCode().equals(info.getBusinessType())) {
            return ProcessTitleConstant.BD_RENEWAL_OVERDUE;
        } else if (WorkOrderBusinessType.SIGN_FOR.getCode().equals(info.getBusinessType())) {
            return ProcessTitleConstant.BD_SIGN_FOR_OVERDUE;
        } else if (WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode().equals(info.getBusinessType())) {
            return ProcessTitleConstant.BD_FOLLOWUP_REMINDER_OVERDUE;
        }
        return ProcessTitleConstant.BD_OVERDUE;
    }

    private WorkOrderContent getWorkOrderOverdueCreate() {
        WorkOrderContent workOrderContent=new WorkOrderContent();
        workOrderContent.setOperateTime(new Date());
        workOrderContent.setOperateAccount("系统");
        workOrderContent.setOperateAction(OperateActionEnum.CREATE_ASSISTANCE.getCode());
        workOrderContent.setProcessorName("--");
        workOrderContent.setDetail("工单待分配");
        return workOrderContent;
    }

    private void updateWorkOrderState(List<WorkorderInfo> workorderInfoList) {
        List<WorkorderInfo> updateList=new ArrayList<>();
        workorderInfoList.forEach(workOrderInfo->{
            //修改子状态
            workOrderInfo.setSubState(globalCommonEventHandler.getSubStateJson(SecondStateEnum.EXPIRED.getCode()));
            WorkorderInfo updateInfo=new WorkorderInfo();
            updateInfo.setId(workOrderInfo.getId());
            updateInfo.setSubState(workOrderInfo.getSubState());
            updateList.add(updateInfo);
        });
        //批量保存
        workorderInfoService.updateBatchById(updateList);

        // 关联的待办任务修改为已超时
        expiredRelatedTodoTask(workorderInfoList);
    }

    private void expiredRelatedTodoTask(List<WorkorderInfo> workorderInfoList) {
        List<TaskInfo> updateList = workorderInfoList.stream()
                .map(this::buildUpdateTodoTask)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(updateList)) {
            taskInfoDao.updateBatchById(updateList);
        }
    }

    private TaskInfo buildUpdateTodoTask(WorkorderInfo workorderInfo) {
        TaskInfo todoTask = globalCommonEventHandler.getRelatedTodoTask(workorderInfo);
        if (Objects.isNull(todoTask)) {
            return null;
        }

        TaskInfo updateInfo = new TaskInfo();
        updateInfo.setId(todoTask.getId());
        updateInfo.setTimeoutTime(workorderInfo.getTimeoutTime());
        updateInfo.setSubState(globalCommonEventHandler.getSubStateJson(SecondStateEnum.EXPIRED.getCode()));
        return updateInfo;
    }

    /**
     * 批量生成健管工单
     * @param workorderInfoList 过期回复工单列表
     */
    private void createHealthManageWorkOrderBatch(List<WorkorderInfo> workorderInfoList) {
        if(CollectionUtils.isEmpty(workorderInfoList)){
            return;
        }
        //查询医生黑名单
        Set<Long> doctorBlackSet=queryDoctorBlackSet();
        //去除黑名单医生的工单--黑名单医生不能产生健管工单
        List<WorkorderInfo> workOrderInfoCreateList=filterDoctorWhiteList(workorderInfoList,doctorBlackSet);
        if(CollectionUtils.isEmpty(workOrderInfoCreateList)){
            return;
        }
        List<WorkorderInfo> healthManageWorkOrderList=new ArrayList<>();
        //<业务类型，工单列表>
        Map<Integer,List<WorkorderInfo>> workOrderInfoListMap=
                workOrderInfoCreateList.stream().collect(Collectors.groupingBy(WorkorderInfo::getBusinessType));
        //私聊工单过期处理
        privateOverdue(workOrderInfoListMap,healthManageWorkOrderList);
        //待支付工单创建
        toBePayOverdue(workOrderInfoListMap,healthManageWorkOrderList);
        // 签收待跟进工单创建
        signForFollowupOverdue(workOrderInfoListMap, healthManageWorkOrderList);
        // 复诊提醒工单创建
        log.info("The last filter list result={}",JSON.toJSONString(healthManageWorkOrderList));
        if(CollectionUtils.isEmpty(healthManageWorkOrderList)){
            log.info("No work list needs to be generated={}",healthManageWorkOrderList);
            return;
        }
        //批量保存
        workorderInfoService.saveBatch(healthManageWorkOrderList);
        //批量创建工单记录
        saveHealthWorkOrderProcess(healthManageWorkOrderList);
        eventRecordService.saveBatchEventRecord(healthManageWorkOrderList, BuriedPointEventType.WORK_ORDER_GENERATE, "");
    }

    private void followupReminderNotice(List<WorkorderInfo> healthManageWorkOrderList) {
        List<WorkOrderFromBdToDaRequest> requestList = healthManageWorkOrderList.stream()
                .filter(workorderInfo -> WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode().equals(workorderInfo.getBusinessType()))
                .map(this::buildWorkOrderFromBdToDaRequest)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(requestList)) {
            return;
        }
        CompletableFuture.runAsync(() -> {
            try {
                JSONObject bdToDaWorkOrderResp = healthDoctorAssistantClient.bdToDaWorkOrder(requestList);
                log.info("followupReminderNotice requestList:{}, bdToDaWorkOrderResp:{}", requestList, bdToDaWorkOrderResp);
            } catch (Exception e) {
                log.error("followupReminderNotice调用bdToDaWorkOrder异常, msg:{}", e.getMessage(), e);
            }
        }, dtpExecutor1);
    }

    private List<WorkorderInfo>  filterCreateDoctorData(List<WorkorderInfo> workOrderInfoList) {
        //要过滤的医生列表
        List<Long> doctorIds=workOrderInfoList.stream().map(item -> {return parseHealthData(item);}).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(doctorIds)){
            //没有查询过滤出复诊提醒相关工单，直接返回
            log.info("followupReminderList get doctorIds is empty or null");
            return new ArrayList<>();
        }
        Map<String, Object> ifFinishBdSubTaskMap = this.queryHealthDoctorInfo(doctorIds);
        if (Objects.isNull(ifFinishBdSubTaskMap)){
            return new ArrayList<>();
        }
        List<Long> resultList = JSON.parseArray(ifFinishBdSubTaskMap.get("data").toString(), Long.class) ;
        if (CollectionUtils.isEmpty(resultList)){
            log.info("OverdueEventHandler#filterCreateDoctorData获取失败获取数据为空, doctorIds:{}, resultList={}", doctorIds,resultList);
            return new ArrayList<>();
        }
        //需要生成健管工单的--bd工单列表
        return getAndFilterWorkOrderInfos(workOrderInfoList, resultList);
    }

    private List<WorkorderInfo> getAndFilterWorkOrderInfos(List<WorkorderInfo> followupReminderList, List<Long> resultList) {
        List<WorkorderInfo> createList = new ArrayList<>();
        for (WorkorderInfo info: followupReminderList){
            HealthExtraInfo healData = JSON.parseObject(info.getExtraInfo(), HealthExtraInfo.class);
            if (resultList.contains(healData.getUcDoctorId())){
                createList.add(info);
            }
        }
        return createList;
    }

    private Long parseHealthData(WorkorderInfo item) {
        HealthExtraInfo healthExtraInfo = JSON.parseObject(item.getExtraInfo(), HealthExtraInfo.class);
        return healthExtraInfo.getUcDoctorId();
    }

    private Map<String, Object> queryHealthDoctorInfo(List<Long> doctorIds) {
        Map<String, Object> ifFinishBdSubTaskMap = new HashMap<>();
        try {
            String resultData  = healthDoctorAssistantClient.judgeIfGenerateDaWorkOrder(doctorIds);
            log.info("OverdueEventHandler judgeIfGenerateDaWorkOrder:{}", resultData);
            ifFinishBdSubTaskMap = JsonUtils.parse(resultData);
            if (Objects.isNull(ifFinishBdSubTaskMap) || ifFinishBdSubTaskMap.get("data") == null) {
                log.error("OverdueEventHandler#filterCreateDoctorData获取失败, doctorIds:{}, resultData={}", doctorIds, resultData);
                return ifFinishBdSubTaskMap;
            }
        }catch (Exception e){
            log.info("调用健康healthDoctorAssistantClient.judgeIfGenerateDaWorkOrder失败 param={},message={}",doctorIds,e.getMessage());
            return null;
        }
        return ifFinishBdSubTaskMap;
    }

    private WorkOrderFromBdToDaRequest buildWorkOrderFromBdToDaRequest(WorkorderInfo workorderInfo) {
        WorkOrderFromBdToDaRequest request = new WorkOrderFromBdToDaRequest();
        request.setBdWorkOrderId(workorderInfo.getParentId());
        request.setDaWorkOrderId(workorderInfo.getId());
        return request;
    }

    private void supplementMedicalRecordOverdue(Map<Integer, List<WorkorderInfo>> workOrderInfoListMap, List<WorkorderInfo> healthManageWorkOrderList) {
        List<WorkorderInfo> workOrderInfoList = workOrderInfoListMap.get(WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD.getCode());
        if (CollectionUtils.isEmpty(workOrderInfoList)) {
            return;
        }
        for (WorkorderInfo workorderInfo : workOrderInfoList) {
            WorkorderInfo healthManageWorkOrderInfo = createHealthManageWorkOrder(workorderInfo, WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD.getCode());
            //添加医助工单列表
            healthManageWorkOrderList.add(healthManageWorkOrderInfo);
        }
    }

    private void waitReceiveOverdue(Map<Integer, List<WorkorderInfo>> workOrderInfoListMap, List<WorkorderInfo> healthManageWorkOrderList) {
        List<WorkorderInfo> workOrderInfoList = workOrderInfoListMap.get(WorkOrderBusinessType.WAIT_RECEIVE.getCode());
        if (CollectionUtils.isEmpty(workOrderInfoList)) {
            return;
        }

        for (WorkorderInfo workorderInfo : workOrderInfoList) {
            if ("1".equals(workorderInfo.getBizId())) {
                continue;
            }

            WorkorderInfo healthManageWorkOrderInfo = createHealthManageWorkOrder(workorderInfo, WorkOrderBusinessType.WAIT_RECEIVE.getCode());
            //添加医助工单列表
            healthManageWorkOrderList.add(healthManageWorkOrderInfo);
        }
    }

    private void reserveNotCompletedOverdue(Map<Integer, List<WorkorderInfo>> workOrderInfoListMap, List<WorkorderInfo> healthManageWorkOrderList) {
        List<WorkorderInfo> workOrderInfoList=workOrderInfoListMap.get(WorkOrderBusinessType.RESERVE_NOT_COMPLETED.getCode());
        if(CollectionUtils.isEmpty(workOrderInfoList)){
            return;
        }
        for(WorkorderInfo workorderInfo:workOrderInfoList){
            WorkorderInfo healthManageWorkOrderInfo= createHealthManageWorkOrder(workorderInfo,WorkOrderBusinessType.RESERVE_NOT_COMPLETED.getCode());
            //添加医助工单列表
            healthManageWorkOrderList.add(healthManageWorkOrderInfo);
        }
    }

    private void reserveMedicalRecordOverdue(Map<Integer, List<WorkorderInfo>> workOrderInfoListMap, List<WorkorderInfo> healthManageWorkOrderList) {
        List<WorkorderInfo> workOrderInfoList=workOrderInfoListMap.get(WorkOrderBusinessType.RESERVE_MEDICAL_RECORD.getCode());
        if(CollectionUtils.isEmpty(workOrderInfoList)){
            return;
        }
        for(WorkorderInfo workorderInfo:workOrderInfoList){
            WorkorderInfo healthManageWorkOrderInfo= createHealthManageWorkOrder(workorderInfo,WorkOrderBusinessType.RESERVE_MEDICAL_RECORD.getCode());
            //添加医助工单列表
            healthManageWorkOrderList.add(healthManageWorkOrderInfo);
        }
    }

    private void followupReminderOverdue(Map<Integer, List<WorkorderInfo>> workOrderInfoListMap, List<WorkorderInfo> healthManageWorkOrderList) {
        List<WorkorderInfo> workOrderInfoList = workOrderInfoListMap.get(WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode());
        if (CollectionUtils.isEmpty(workOrderInfoList)) {
            return;
        }
        //查询过滤复诊与预约需要生成工单的医生列表
        List<WorkorderInfo> crateWorkOrders = this.filterCreateDoctorData(workOrderInfoList);
        for (WorkorderInfo workorderInfo : crateWorkOrders) {
//            WorkorderInfo healthManageWorkOrderInfo = createHealthManageWorkOrder(workorderInfo, WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode());
            //创建健管工单
            WorkorderInfo healthManageWorkorderInfo = WorkOrderUtils.createEmptyWorkOrder(workorderInfo.getId(), WorkOrderType.DA_FOLLOW.getCode(),
                    WorkOrderSource.SYSTEM.getCode(), WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode());
            // 设置工单标题
            healthManageWorkorderInfo.setPriority(workorderInfo.getPriority());
            healthManageWorkorderInfo.setState(WorkOrderState.TO_BE_ALLOCATE.getCode());

            HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);

            String titleTemplate = workOrderProperties.getContentTemplate().getFollowupReminderTitleTemplate();
            healthManageWorkorderInfo.setTitle(String.format(titleTemplate, healthExtraInfo.getUcDoctorName()));

            healthExtraInfo.setRequestId(null);
            healthExtraInfo.setAcceptorId(null);
            healthExtraInfo.setAcceptorName(null);
            healthExtraInfo.setErpSn(null);
            healthExtraInfo.setWorkOrderTask("请确认协助患者向医生确认明日是否能正常复诊");
            healthManageWorkorderInfo.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));

            //添加医助工单列表
            healthManageWorkOrderList.add(healthManageWorkorderInfo);
        }

    }
    private void renewalOverdue(Map<Integer, List<WorkorderInfo>> workOrderInfoListMap, List<WorkorderInfo> healthManageWorkOrderList) {
        List<WorkorderInfo> workOrderInfoList=workOrderInfoListMap.get(WorkOrderBusinessType.RENEWAL_APPLICATION.getCode());
        if(CollectionUtils.isEmpty(workOrderInfoList)){
            return;
        }
        for(WorkorderInfo workorderInfo:workOrderInfoList){
            WorkorderInfo healthManageWorkOrderInfo= createHealthManageWorkOrder(workorderInfo,WorkOrderBusinessType.RENEWAL_APPLICATION.getCode());
            //添加医助工单列表
            healthManageWorkOrderList.add(healthManageWorkOrderInfo);
        }
    }

    private void signForFollowupOverdue(Map<Integer, List<WorkorderInfo>> workOrderInfoListMap, List<WorkorderInfo> healthManageWorkOrderList) {
        List<WorkorderInfo> workOrderInfoList = workOrderInfoListMap.get(WorkOrderBusinessType.SIGN_FOR.getCode());
        if (CollectionUtils.isEmpty(workOrderInfoList)) {
            return;
        }
        for (WorkorderInfo workorderInfo : workOrderInfoList) {
            WorkorderInfo healthManageWorkOrderInfo = createHealthManageWorkOrder(workorderInfo, WorkOrderBusinessType.SIGN_FOR.getCode());
            //添加医助工单列表
            healthManageWorkOrderList.add(healthManageWorkOrderInfo);
        }
    }

    private List<WorkorderInfo> filterDoctorWhiteList(List<WorkorderInfo> workorderInfoList, Set<Long> doctorBlackSet) {
        return workorderInfoList.stream().filter(info->{
            HealthExtraInfo healthExtraInfo=JsonUtils.parseObject(info.getExtraInfo(),HealthExtraInfo.class);
            return !doctorBlackSet.contains(healthExtraInfo.getDoctorId());
        }).collect(Collectors.toList());
    }


    private Set<Long> queryDoctorBlackSet() {
        JSONObject jsonObject=healthDoctorAssistantClient.doctorBlackList();
        if(jsonObject.get("data")==null){
            return new HashSet<>();
        }
        List<Long> list= JSON.parseArray(jsonObject.get("data").toString(),Long.class) ;
        if(CollectionUtils.isEmpty(list)){
            return new HashSet<>();
        }
        return new HashSet<>(list);
    }

    private void saveHealthWorkOrderProcess(List<WorkorderInfo> healthManageWorkOrderList) {
        List<WorkorderProcess> processList=new ArrayList<>();
        healthManageWorkOrderList.forEach(info->{
            WorkOrderContent workOrderContent=getWorkOrderOverdueCreate();
            WorkorderProcess process=globalCommonEventHandler.packageWorkOrderProcess(info, workOrderContent,
                    WorkOrderEventType.OVERDUE_EVENT.getCode(),WorkOrderState.TO_BE_ALLOCATE.getCode(),GlobalCommonEventHandler.NULL_JSON);
            process.setProcessTitle(ProcessTitleConstant.ASSISTANT_COMMON_CREATE);
            processList.add(process);
        });
        workorderProcessService.saveBatch(processList);
    }

    /**
     * 待支付过期
     */
    private void toBePayOverdue(Map<Integer, List<WorkorderInfo>> workOrderInfoListMap, List<WorkorderInfo> healthManageWorkOrderList) {
        //待支付健管工单生成开关
        if (toBePaySwitch) {
            return;
        }
        List<WorkorderInfo> workOrderInfoList=workOrderInfoListMap.get(WorkOrderBusinessType.TO_BE_PAY.getCode());
        if(CollectionUtils.isEmpty(workOrderInfoList)){
            return;
        }
//        List<WorkorderInfo> noDealWorkOrderList=checkToBePayDeal(workOrderInfoList);
//        if(CollectionUtils.isEmpty(noDealWorkOrderList)){
//            return;
//        }
//        for(WorkorderInfo workorderInfo:noDealWorkOrderList){
        for(WorkorderInfo workorderInfo : workOrderInfoList) {
            WorkorderInfo healthManageWorkOrderInfo = createHealthManageWorkOrder(workorderInfo, WorkOrderBusinessType.TO_BE_PAY.getCode());
            HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
            String workOrderTask = MessageFormat.format("{0}医生向{1}患者开具了一个处方，仍未购买", healthExtraInfo.getUcDoctorName(), healthExtraInfo.getUcPatientName());
            healthExtraInfo.setWorkOrderTask(workOrderTask);
            healthManageWorkOrderInfo.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));

            //添加医助工单列表
            healthManageWorkOrderList.add(healthManageWorkOrderInfo);
        }
    }

    private List<WorkorderInfo> checkToBePayDeal(List<WorkorderInfo> workOrderInfoList) {
        List<ToBePayDealDto> toBePayDealDtoList=new ArrayList<>();
        workOrderInfoList.forEach(workOrderInfo -> {
            HealthExtraInfo extraInfo=JsonUtils.parseObject(workOrderInfo.getExtraInfo(),HealthExtraInfo.class);
            ToBePayDealDto toBePayDealDto=new ToBePayDealDto();
            toBePayDealDto.setWorkOrderId(workOrderInfo.getId());
            toBePayDealDto.setUcDoctorId(extraInfo.getUcDoctorId());
            toBePayDealDto.setUcPatientId(extraInfo.getUcPatientId());
            toBePayDealDto.setSerialNumber(extraInfo.getSerialNumber());
            toBePayDealDtoList.add(toBePayDealDto);
        });
        //调用健康接口
        List<ToBePayDealDto> dealDtoList=healthDoctorAssistantClient.getToBePayDealDtos(toBePayDealDtoList);
        if(CollectionUtils.isEmpty(dealDtoList)){
            return null;
        }
        Map<Long,Integer> dealMap=dealDtoList.stream().collect(Collectors.toMap(ToBePayDealDto::getWorkOrderId,ToBePayDealDto::getIsDeal));
        return workOrderInfoList.stream().filter(workOrderInfo-> !IsCommunicateEnum.COMMUNICATE.getCode().equals(dealMap.get(workOrderInfo.getId()))).collect(Collectors.toList());
    }

    private void buildRecordOverdue(Map<Integer,List<WorkorderInfo>> workOrderInfoListMap,List<WorkorderInfo> healthManageWorkOrderList) {
        List<WorkorderInfo> workorderInfoList=workOrderInfoListMap.get(WorkOrderBusinessType.BUILD_RECORD.getCode());
        if(CollectionUtils.isEmpty(workorderInfoList)){
            return;
        }
        for(WorkorderInfo workorderInfo:workorderInfoList){
            WorkorderInfo healthManageWorkorderInfo= createHealthManageWorkOrder(workorderInfo,WorkOrderBusinessType.BUILD_RECORD.getCode());
            //添加医助工单列表
            healthManageWorkOrderList.add(healthManageWorkorderInfo);
        }
    }
    private void privateOverdue(Map<Integer,List<WorkorderInfo>> workOrderInfoListMap,List<WorkorderInfo> healthManageWorkOrderList) {
        List<WorkorderInfo> workorderInfoList=workOrderInfoListMap.get(WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode());
        if(CollectionUtils.isEmpty(workorderInfoList)){
            return;
        }
        for(WorkorderInfo workorderInfo:workorderInfoList){
            //该医生-患者存在待分配/待处理/处理中所有类型--健管工单
            long count=queryWorkOrderCount(workorderInfo);
            if(count>0){
                continue;
            }
            WorkorderInfo healthManageWorkorderInfo= createHealthManageWorkOrder(workorderInfo,WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode());
            //添加医助工单列表
            healthManageWorkOrderList.add(healthManageWorkorderInfo);
        }
    }

    /**
     * 该医生-患者存在待分配/待处理/处理中所有类型 健管工单
     * @param workorderInfo 工单信息
     * @return 数量
     */
    private long queryWorkOrderCount(WorkorderInfo workorderInfo) {
        Asserts.notNull(JSON.parseObject(workorderInfo.getExtraInfo()).get("ucDoctorId"),"工单ucDoctorId不能为空:"+workorderInfo.getId());
        Asserts.notNull(JSON.parseObject(workorderInfo.getExtraInfo()).get("ucPatientId"),"工单ucPatientId不能为空:"+workorderInfo.getId());
        Long ucDoctorId=Long.valueOf(JSON.parseObject(workorderInfo.getExtraInfo()).get("ucDoctorId").toString());
        Long ucPatientId=Long.valueOf(JSON.parseObject(workorderInfo.getExtraInfo()).get("ucPatientId").toString());
        //查询状态
        Set<Integer> stateSet=new HashSet<>();
        stateSet.add(WorkOrderState.TO_BE_ALLOCATE.getCode());
        stateSet.add(WorkOrderState.PENDING.getCode());
        stateSet.add(WorkOrderState.DOING.getCode());
        return workorderInfoService.getWorkOrderCountByUserId(ucDoctorId, ucPatientId, stateSet,null,WorkOrderType.DA_FOLLOW.getCode());
    }

    private WorkorderInfo createHealthManageWorkOrder(WorkorderInfo workorderInfo, Integer workOrderBusinessType) {
        //创建健管工单
        WorkorderInfo healthManageWorkorderInfo=WorkOrderUtils.createEmptyWorkOrder(workorderInfo.getId(), WorkOrderType.DA_FOLLOW.getCode(),
                WorkOrderSource.SYSTEM.getCode(),workOrderBusinessType);
        // 设置工单标题
        String ucPatientName=getUcPatientName(workorderInfo.getExtraInfo());
        if(StringUtils.isNotBlank(ucPatientName)) {
            String titleTemplate = workOrderProperties.getContentTemplate().getFollowTitleTemplate();
            healthManageWorkorderInfo.setTitle(String.format(titleTemplate, WorkOrderUtils.renamePatientName(ucPatientName)));
        }else {
            healthManageWorkorderInfo.setTitle(workOrderProperties.getContentTemplate().getNoNameFollowTitleTemplate());
        }
        healthManageWorkorderInfo.setPriority(workorderInfo.getPriority());
        healthManageWorkorderInfo.setState(WorkOrderState.TO_BE_ALLOCATE.getCode());

        HealthExtraInfo healthExtraInfo=JsonUtils.parseObject(workorderInfo.getExtraInfo(),HealthExtraInfo.class);
        healthExtraInfo.setRequestId(null);
        healthExtraInfo.setAcceptorId(null);
        healthExtraInfo.setAcceptorName(null);
        healthExtraInfo.setErpSn(null);
        healthManageWorkorderInfo.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));
        return healthManageWorkorderInfo;
    }

    private String getUcPatientName(String extraInfo) {
        Object ucPatientName = JSON.parseObject(extraInfo).get("ucPatientName");
        if(ucPatientName!=null){
            return ucPatientName.toString();
        }
        return null;
    }


    private void checkParam(WorkOrderEvent<OverdueEventReq, Object> event) {
        Asserts.notNull(event.request(),"事件参数不能为空");
        Asserts.notEmpty(event.request().getEventName(),"事件名称不能为空");
        Asserts.notNull(event.request().getTenantId(),"租户id不能为空");
    }

    public void testOverdue(Long workOrderId){
        //查询过期工单列表
        List<WorkorderInfo> workorderInfoList=new ArrayList<>();
        WorkorderInfo workorderInfo=workorderInfoService.getById(workOrderId);
        Set<Integer> stateSet=new HashSet<>();
        stateSet.add(1);
        stateSet.add(100);
        stateSet.add(101);
        Asserts.isTrue(stateSet.contains(workorderInfo.getState()),"该状态不能过期操作");
        workorderInfoList.add(workorderInfo);
        if(CollectionUtils.isEmpty(workorderInfoList)){
            return;
        }
        handlerOverDue(workorderInfoList);
    }
}
