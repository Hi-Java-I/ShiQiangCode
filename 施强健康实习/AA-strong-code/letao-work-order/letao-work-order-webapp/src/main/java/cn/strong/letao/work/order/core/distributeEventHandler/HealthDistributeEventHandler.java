//package cn.strong.letao.work.order.core.distributeEventHandler;
//
//import cn.hutool.core.collection.CollectionUtil;
//import cn.strong.common.utils.CollectionUtils;
//import cn.strong.common.utils.JsonUtils;
//import cn.strong.letao.work.order.config.MqProperties;
//import cn.strong.letao.work.order.config.ProcessTitleConstant;
//import cn.strong.letao.work.order.constants.*;
//import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
//import cn.strong.letao.work.order.core.WorkOrderEvent;
//import cn.strong.letao.work.order.core.WorkOrderEventHandler;
//import cn.strong.letao.work.order.core.remote.HealthDoctorAssistantClient;
//import cn.strong.letao.work.order.facade.UserSelectFacade;
//import cn.strong.letao.work.order.model.WorkorderInfo;
//import cn.strong.letao.work.order.model.WorkorderProcess;
//import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
//import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
//import cn.strong.letao.work.order.model.request.distribute.HealthWorkOrderAllocateDto;
//import cn.strong.letao.work.order.model.request.distribute.WorkOrderAllocateDto;
//import cn.strong.letao.work.order.service.WorkorderInfoService;
//import cn.strong.letao.work.order.service.WorkorderProcessService;
//import cn.strong.letao.work.order.utils.ConvertUtils;
//import com.alibaba.fastjson.JSONObject;
//import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
//import io.swagger.annotations.Api;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//import org.apache.rocketmq.spring.core.RocketMQTemplate;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//import org.springframework.transaction.annotation.Transactional;
//
//import javax.annotation.Resource;
//import java.time.LocalDateTime;
//import java.util.*;
//import java.util.concurrent.CompletableFuture;
//import java.util.stream.Collectors;
//
///**
// * @author wangjie
// */
//@Api("健康分配事件处理器")
//@Component
//@Slf4j
//public class HealthDistributeEventHandler implements WorkOrderEventHandler<Object,Object> {
//
//    @Resource
//    RocketMQTemplate rocketMQTemplate;
//    @Resource
//    WorkorderInfoService workorderInfoService;
//    @Resource
//    UserSelectFacade userSelectFacade;
//    @Resource
//    HealthDoctorAssistantClient healthDoctorAssistantClient;
//    @Resource
//    GlobalCommonEventHandler globalCommonEventHandler;
//    @Resource
//    WorkorderProcessService workorderProcessService;
//
//    /**
//     * 工单处理上限
//     */
//    @Value("${da.work.order.limit:50}")
//    private Integer workOrderLimit;
//    /**
//     * 一次工单分配数量限制
//     */
//    @Value("${once.work.order.limit:200}")
//    private Integer onceWorkOrderLimit;
//
//    @Override
//    public Object parseRequest(String request) {
//        return null;
//    }
//
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public void handle(WorkOrderEvent<Object, Object> event)  {
//        WorkOrderAllocateDto workOrderAllocateDto=queryWorkOrderAllocateDto();
//        //待分配的工单列表   onceWorkOrderLimit 单次分配数量
//        List<WorkorderInfo> workOrderInfoList=workorderInfoService.queryToBeAllocateWorkOrder(onceWorkOrderLimit, TenantIdEnum.STRONG_HEALTH.getCode());
//        if(CollectionUtils.isEmpty(workOrderInfoList)){
//            log.info("可分配的工单不存在");
//            return;
//        }
//        //分配完成列表,包含预分配
//        List<WorkorderInfo> allocatedList=new ArrayList<>();
//        List<WorkorderInfo> blackDoctorInvalidList=new ArrayList<>();
//        for(WorkorderInfo workorderInfo:workOrderInfoList){
//            WorkorderInfo allocatedWorkOrder=allocateWorkOrder(workOrderAllocateDto,workorderInfo,blackDoctorInvalidList);
//            if(allocatedWorkOrder!=null){
//                //增加工单分配人erp号
//                allocatedWorkOrderAddErpSn(allocatedWorkOrder,workOrderAllocateDto);
//                allocatedList.add(allocatedWorkOrder);
//            }
//        }
//        updatePendingList(allocatedList);
//        saveWorkOrderProcess(allocatedList);
//        //异步通知-施强健康分配完成
//        sendHealthNotice(allocatedList,workOrderAllocateDto.getErpUserIdMap());
//        CompletableFuture.runAsync(()->{
//            final List<WorkorderInfo> invalidList= ConvertUtils.sourceToTarget(blackDoctorInvalidList,WorkorderInfo.class);
//            log.info("invalidList"+JsonUtils.toJSONString(invalidList));
//            globalCommonEventHandler.invalidWorkOrderBatch(invalidList,SecondStateEnum.CONDITION_INVALID.getCode(),WorkOrderEventType.HEALTH_DISTRIBUTE_EVENT);
//        });
//        log.info("分配完成");
//    }
//
//    private void saveWorkOrderProcess(List<WorkorderInfo> allocatedList) {
//        if(CollectionUtils.isEmpty(allocatedList)){
//            return;
//        }
//        Set<Long> parentIdSet=getParentWorkOrderIdSet(allocatedList);
//        //查询工单-处理流程待处理
//        Map<Long,String> workorderProcessMap=getWorkOrderProcessList(parentIdSet);
//        List<WorkorderProcess> workOrderProcessList=new ArrayList<>();
//        for(WorkorderInfo workorderInfo:allocatedList){
//            HealthExtraInfo healthExtraInfo=JsonUtils.parseObject(workorderInfo.getExtraInfo(),HealthExtraInfo.class);
//            WorkOrderContent workOrderContent=getWorkOrderProcessContent(workorderProcessMap,workorderInfo.getParentId(),healthExtraInfo);
//            WorkorderProcess workorderProcess=globalCommonEventHandler.packageWorkOrderProcess(workorderInfo,
//                    workOrderContent, WorkOrderEventType.HEALTH_DISTRIBUTE_EVENT.getCode(),WorkOrderState.PENDING.getCode(),null);
//            workorderProcess.setProcessTitle(String.format(ProcessTitleConstant.distribute,healthExtraInfo.getUcBDName()));
//            workOrderProcessList.add(workorderProcess);
//        }
//        workorderProcessService.saveBatch(workOrderProcessList);
//    }
//
//
//    private Set<Long> getParentWorkOrderIdSet(List<WorkorderInfo> allocatedList) {
//        Set<Long> parentIdSet=new HashSet<>();
//        for(WorkorderInfo workorderInfo:allocatedList){
//            if(workorderInfo.getParentId() !=0){
//                parentIdSet.add(workorderInfo.getParentId());
//            }
//        }
//        return parentIdSet;
//    }
//
//    /**
//     * 查询销售工单-流程--工单创建
//     */
//    private Map<Long, String> getWorkOrderProcessList(Set<Long> workOrderIdSet) {
//        Map<Long,String> map=new HashMap<>(16);
//        if(CollectionUtil.isEmpty(workOrderIdSet)){
//            return map;
//        }
//        LambdaQueryWrapper<WorkorderProcess> query=new LambdaQueryWrapper<>();
//        query.eq(WorkorderProcess::getProcessState,WorkOrderState.PENDING.getCode());
//        query.in(WorkorderProcess::getWorkorderId,workOrderIdSet);
//        query.orderByDesc(WorkorderProcess::getId);
//        List<WorkorderProcess> workorderProcessList=workorderProcessService.list(query);
//        if(CollectionUtil.isEmpty(workorderProcessList)){
//            return map;
//        }
//        workorderProcessList.forEach(workorderProcess -> {
//            map.put(workorderProcess.getWorkorderId(),workorderProcess.getContent());
//        });
//        return map;
//    }
//
//
//    /**
//     * 获取工单分配内容
//     *
//     */
//    private WorkOrderContent getWorkOrderProcessContent(Map<Long, String> workorderProcessMap, Long parentId, HealthExtraInfo healthExtraInfo) {
//        WorkOrderContent workOrderContent=new WorkOrderContent();
//        if(workorderProcessMap.get(parentId)!=null){
//            workOrderContent=JsonUtils.parseObject(workorderProcessMap.get(parentId),WorkOrderContent.class);
//        }
//        workOrderContent.setOperateTime(new Date());
//        workOrderContent.setOperateAccount("系统");
//        workOrderContent.setOperateAction(OperateActionEnum.ALLOCATE.getCode());
//        workOrderContent.setProcessorName(healthExtraInfo.getAcceptorName());
//        workOrderContent.setDetail("工单待处理");
//        return workOrderContent;
//    }
//
//    private void allocatedWorkOrderAddErpSn(WorkorderInfo allocatedWorkOrder, WorkOrderAllocateDto workOrderAllocateDto) {
//        Map<String,Long> erpUserIdMap=workOrderAllocateDto.getErpUserIdMap();
//        String erpSn=getErpSnByUserId(allocatedWorkOrder.getBelongUserId(),erpUserIdMap);
//        //医助名称map<erpid,name>
//        Map<String,String> assistantNameMap=workOrderAllocateDto.getAssistantNameMap();
//        if(StringUtils.isBlank(erpSn)){
//            return;
//        }
//        HealthExtraInfo healthExtraInfo=JsonUtils.parseObject(allocatedWorkOrder.getExtraInfo(),HealthExtraInfo.class);
//        healthExtraInfo.setErpSn(erpSn);
//        healthExtraInfo.setAcceptorName(assistantNameMap.get(erpSn));
//        allocatedWorkOrder.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));
//    }
//
//    private String getErpSnByUserId(Long belongUserId, Map<String, Long> erpUserIdMap) {
//        if(CollectionUtils.isEmpty(erpUserIdMap)){
//            return null;
//        }
//        for(Map.Entry<String, Long> entry:erpUserIdMap.entrySet()){
//            if(entry.getValue().equals(belongUserId)){
//                return entry.getKey();
//            }
//        }
//        return null;
//    }
//
//    private WorkOrderAllocateDto queryWorkOrderAllocateDto() {
//        HealthWorkOrderAllocateDto healthWorkOrderAllocateDto=queryHealthWorkOrderAllocateDto();
//        //可用医助列表--对应类型<erpId,类型>
//        Map<String, Integer> usableTypeMap=healthWorkOrderAllocateDto.getUsableTypeMap();
//        //坐班中医助----对应类型<erpId,类型>
//        Map<String, Integer> onDutyTypeMap=healthWorkOrderAllocateDto.getOnDutyTypeMap();
//
//        //可用医助map<erpId,userId>
//        Map<String,Long> erpUserIdMap=getErpUserIdMap(usableTypeMap.keySet());
//        //可用医助列表--对应类型<userId,类型>
//        Map<Long, Integer> usableMap=getUserIdMapByErp(usableTypeMap,erpUserIdMap);
//        //坐班中医助列表--对应类型<userId,类型>
//        Map<Long, Integer> onDutyMap=getUserIdMapByErp(onDutyTypeMap,erpUserIdMap);
//
//        //医助--坐班中列表 onDutyMap获取
//        List<Long> onDutyAssistantList=new ArrayList<>();
//        //测试医助-坐班中列表
//        List<Long> onDutyTestAssistantList=new ArrayList<>();
//        //组装坐班中列表数据
//        buildOnDutyAssistantList(onDutyAssistantList,onDutyTestAssistantList,onDutyMap);
//
//        //全部可用医助 已有群组列表(待处理，处理中)--查询自己的数据
//        Map<Long, Set<String>> allAssistantGroupIdMap=workorderInfoService.queryExistGroup(new ArrayList<>(usableMap.keySet()));
//        //医助--已有群列表
//        Map<Long, Set<String>> assistantGroupIdMap=new HashMap<>();
//        //测试医助-已有群列表
//        Map<Long, Set<String>> testAssistantGroupIdMap=new HashMap<>();
//        //组装数据--医助、测试医助群列表
//        buildAssistantGroupIdMap(assistantGroupIdMap,testAssistantGroupIdMap,allAssistantGroupIdMap,usableMap);
//
//        //当前坐班状态的医助和对应的工单数(待处理，处理中)--查询自己工单数据
//        Map<Long,Integer> allAssistantWorkOrderNumMap=workorderInfoService.queryOnDutyWorkOrderNum(new ArrayList<>(onDutyMap.keySet()));
//        //医助--已有工单数
//        Map<Long,Integer> assistantWorkOrderNumMap=new HashMap<>();
//        //测试医助-已有工单数
//        Map<Long,Integer> testAssistantWorkOrderNumMap=new HashMap<>();
//        //数据分离
//        buildAssistantWorkOrderNumMap(assistantWorkOrderNumMap,testAssistantWorkOrderNumMap,allAssistantWorkOrderNumMap,usableMap);
//
//        WorkOrderAllocateDto workOrderAllocateDto=new WorkOrderAllocateDto();
//        workOrderAllocateDto.setTestDoctorIdList(healthWorkOrderAllocateDto.getTestDoctorIdList());
//        workOrderAllocateDto.setBlackDoctorIdList(healthWorkOrderAllocateDto.getBlackDoctorIdList());
//        workOrderAllocateDto.setAssistantIdList(onDutyAssistantList);
//        workOrderAllocateDto.setTestAssistantIdList(onDutyTestAssistantList);
//        workOrderAllocateDto.setTestAssistantWorkOrderNumMap(testAssistantWorkOrderNumMap);
//        workOrderAllocateDto.setAssistantWorkOrderNumMap(assistantWorkOrderNumMap);
//        workOrderAllocateDto.setAssistantGroupIdMap(assistantGroupIdMap);
//        workOrderAllocateDto.setTestAssistantGroupIdMap(testAssistantGroupIdMap);
//        workOrderAllocateDto.setErpUserIdMap(erpUserIdMap);
//        workOrderAllocateDto.setAssistantNameMap(healthWorkOrderAllocateDto.getAssistantNameMap());
//        return workOrderAllocateDto;
//    }
//
//    private HealthWorkOrderAllocateDto queryHealthWorkOrderAllocateDto() {
//        JSONObject jsonObject=healthDoctorAssistantClient.queryAllocateInfo();
//        if(jsonObject==null){
//            jsonObject=new JSONObject();
//        }
//        log.info("施强健康工单分配参数:"+jsonObject.toJSONString());
//        HealthWorkOrderAllocateDto healthWorkOrderAllocateDto=JsonUtils.parseObject(jsonObject.toJSONString(),HealthWorkOrderAllocateDto.class);
//        if(healthWorkOrderAllocateDto==null){
//            healthWorkOrderAllocateDto=new HealthWorkOrderAllocateDto();
//        }
//        if(healthWorkOrderAllocateDto.getTestDoctorIdList()==null){
//            healthWorkOrderAllocateDto.setTestDoctorIdList(new ArrayList<>());
//        }
//        if(healthWorkOrderAllocateDto.getBlackDoctorIdList()==null){
//            healthWorkOrderAllocateDto.setBlackDoctorIdList(new ArrayList<>());
//        }
//        if(healthWorkOrderAllocateDto.getUsableTypeMap()==null){
//            healthWorkOrderAllocateDto.setUsableTypeMap(new HashMap<>());
//        }
//        if(healthWorkOrderAllocateDto.getOnDutyTypeMap()==null){
//            healthWorkOrderAllocateDto.setOnDutyTypeMap(new HashMap<>());
//        }
//        if(healthWorkOrderAllocateDto.getAssistantNameMap()==null){
//            healthWorkOrderAllocateDto.setAssistantNameMap(new HashMap<>());
//        }
//        return healthWorkOrderAllocateDto;
//    }
//
//    private void buildAssistantWorkOrderNumMap(Map<Long, Integer> assistantWorkOrderNumMap
//            , Map<Long, Integer> testAssistantWorkOrderNumMap, Map<Long, Integer> allAssistantWorkOrderNumMap, Map<Long, Integer> usableMap) {
//        if(allAssistantWorkOrderNumMap==null || allAssistantWorkOrderNumMap.size()==0){
//            return;
//        }
//        for(Map.Entry<Long, Integer> entry:allAssistantWorkOrderNumMap.entrySet()){
//            if(DoctorAssistantTypeEnum.DOCTOR_ASSISTANT.getCode().equals(usableMap.get(entry.getKey()))){
//                assistantWorkOrderNumMap.put(entry.getKey(), entry.getValue());
//            }
//            if(DoctorAssistantTypeEnum.TEST_DOCTOR_ASSISTANT.getCode().equals(usableMap.get(entry.getKey()))){
//                testAssistantWorkOrderNumMap.put(entry.getKey(), entry.getValue());
//            }
//
//        }
//    }
//
//    private void buildAssistantGroupIdMap(Map<Long, Set<String>> assistantGroupIdMap
//            , Map<Long, Set<String>> testAssistantGroupIdMap, Map<Long, Set<String>> allAssistantGroupIdMap,Map<Long, Integer> usableMap) {
//        if(allAssistantGroupIdMap==null || allAssistantGroupIdMap.size()==0){
//            return;
//        }
//        for(Map.Entry<Long, Set<String>> entry:allAssistantGroupIdMap.entrySet()){
//            Long userId=entry.getKey();
//            //医助群列表
//            if(DoctorAssistantTypeEnum.DOCTOR_ASSISTANT.getCode().equals(usableMap.get(userId))){
//                assistantGroupIdMap.put(entry.getKey(),entry.getValue());
//            }
//            //测试医助 群列表
//            if(DoctorAssistantTypeEnum.TEST_DOCTOR_ASSISTANT.getCode().equals(usableMap.get(userId))){
//                testAssistantGroupIdMap.put(entry.getKey(),entry.getValue());
//            }
//        }
//
//    }
//
//    private void buildOnDutyAssistantList(List<Long> onDutyAssistantList, List<Long> onDutyTestAssistantList,
//                                          Map<Long, Integer> onDutyMap) {
//        if(onDutyMap==null || onDutyMap.size()==0){
//            return;
//        }
//        for(Map.Entry<Long, Integer> entry:onDutyMap.entrySet()){
//            Integer type=entry.getValue();
//            if(DoctorAssistantTypeEnum.DOCTOR_ASSISTANT.getCode().equals(type)){
//                onDutyAssistantList.add(entry.getKey());
//            }
//            if(DoctorAssistantTypeEnum.TEST_DOCTOR_ASSISTANT.getCode().equals(type)){
//                onDutyTestAssistantList.add(entry.getKey());
//            }
//
//        }
//    }
//
//    /**
//     * map<erpId,医助类型>--->map<userId,医助类型>
//     */
//    private Map<Long, Integer> getUserIdMapByErp(Map<String, Integer> usableTypeMap, Map<String, Long> erpUserIdMap) {
//        Map<Long, Integer> usableUserIdMap=new HashMap<>();
//        if(usableTypeMap==null||erpUserIdMap==null){
//            return usableUserIdMap;
//        }
//        for(Map.Entry<String, Integer> entry:usableTypeMap.entrySet()){
//            String erpId=entry.getKey();
//            Integer assistantType=entry.getValue();
//            if(erpUserIdMap.get(erpId)!=null){
//                usableUserIdMap.put(erpUserIdMap.get(erpId),assistantType);
//            }
//        }
//        return usableUserIdMap;
//    }
//
//    private WorkorderInfo allocateWorkOrder(WorkOrderAllocateDto workOrderAllocateDto, WorkorderInfo workorderInfo,List<WorkorderInfo> blackDoctorInvalidList) {
//        //医生医生id
//        Long doctorId= JsonUtils.parseObject(workorderInfo.getExtraInfo(),HealthExtraInfo.class).getDoctorId();
//        List<Long> testDoctorIdList=workOrderAllocateDto.getTestDoctorIdList();
//        List<Long> blackDoctorIdList=workOrderAllocateDto.getBlackDoctorIdList();
//        //判断医生是否在黑名单
//        if(blackDoctorIdList.contains(doctorId)){
//            blackDoctorInvalidList.add(workorderInfo);
//            return null;
//        }
//        //测试医助分配,正式医助分配
//        if(testDoctorIdList.contains(doctorId)){
//            return allocateAssistantByWork(workOrderAllocateDto.getTestAssistantWorkOrderNumMap(),
//                    workOrderAllocateDto.getTestAssistantGroupIdMap(),workOrderLimit,workorderInfo);
//        }else {
//            return allocateAssistantByWork(workOrderAllocateDto.getAssistantWorkOrderNumMap(),
//                    workOrderAllocateDto.getAssistantGroupIdMap(),workOrderLimit,workorderInfo);
//        }
//    }
//
//    /**
//     * 根据erpId查询对应的userId
//     */
//    private Map<String, Long> getErpUserIdMap(Set<String> usableErpSn) {
//        if(CollectionUtils.isEmpty(usableErpSn)){
//            return new HashMap<>();
//        }
//        return userSelectFacade.getErpMapByErpSnList(new ArrayList<>(usableErpSn));
//    }
//
//    private void sendHealthNotice(List<WorkorderInfo> allocatedList, Map<String, Long> usableErpUserIdMap) {
//        if(CollectionUtils.isEmpty(allocatedList) || usableErpUserIdMap.size()==0){
//            return;
//        }
//        //分配工单完成用户
//        Set<Long> allocateUserId = allocatedList.stream().filter(e -> WorkOrderState.PENDING.getCode().equals(e.getState()))
//                .map(WorkorderInfo::getBelongUserId).collect(Collectors.toSet());
//
//        if(CollectionUtils.isEmpty(allocateUserId)){
//            return;
//        }
//        //map<userId,erpSn>
//        Map<Long, String> userIdErpMap=new HashMap<>();
//        usableErpUserIdMap.keySet().forEach(key->{
//            userIdErpMap.put(usableErpUserIdMap.get(key),key);
//        });
//        //转换成对应的erp号
//        Set<String> erpSnSet=new HashSet<>();
//        allocateUserId.forEach(userId->{
//            erpSnSet.add(userIdErpMap.get(userId));
//        });
//        //异步通知--投递到mq
//        String destination= MqProperties.commonTopic +MqProperties.SEPARATOR+MqProperties.workOrderAllocateTag;
//        rocketMQTemplate.syncSend(destination,erpSnSet);
//        log.info("mq发送成功");
//    }
//
//
//    /**
//     * 更新分配的工单信息
//     *
//     * @param allocatedList 已分配的工单
//     */
//    private void updatePendingList(List<WorkorderInfo> allocatedList) {
//        if (CollectionUtils.isEmpty(allocatedList)) {
//            return;
//        }
//        updatePendingListBatch(allocatedList);
//        //工单处理工程
////        globalCommonEventHandler.saveWorkOrderProcess();
//    }
//
//    private void updatePendingListBatch(List<WorkorderInfo> allocatedList) {
//        List<WorkorderInfo> updateList=new ArrayList<>();
//        //只需要更新3个字段
//        for (WorkorderInfo workorderInfo:allocatedList){
//            WorkorderInfo updateWorkOrderInfo=new WorkorderInfo();
//            updateWorkOrderInfo.setId(workorderInfo.getId());
//            updateWorkOrderInfo.setBelongUserId(workorderInfo.getBelongUserId());
//            updateWorkOrderInfo.setStartTime(workorderInfo.getStartTime());
//            updateWorkOrderInfo.setState(workorderInfo.getState());
//            updateWorkOrderInfo.setExtraInfo(workorderInfo.getExtraInfo());
//            updateList.add(updateWorkOrderInfo);
//        }
//        workorderInfoService.updateBatchById(updateList);
//    }
//
//    /**
//     * 优先分配 同一会话id 的医生助手
//     * @param workorderInfo 工单信息
//     * @param ucAssistantGroupIdMap 健管-已有群组列表
//     * @return 医助id
//     */
//    private Long allotByGroupId(WorkorderInfo workorderInfo, Map<Long, Set<String>> ucAssistantGroupIdMap) {
//        String extraInfoString=workorderInfo.getExtraInfo();
//        HealthExtraInfo extraInfo=JSONObject.parseObject(extraInfoString,HealthExtraInfo.class);
//
//        for (Long ucAssistantId : ucAssistantGroupIdMap.keySet()) {
//            //健管-群组列表
//            Set<String> groupSet = ucAssistantGroupIdMap.get(ucAssistantId);
//            if (CollectionUtils.isEmpty(groupSet)) {
//                continue;
//            }
//            if (checkGroupId(extraInfo.getAssistantPatientGroupId()) && groupSet.contains(extraInfo.getAssistantPatientGroupId())) {
//                    addUcAssistantIdGroupId(ucAssistantId, extraInfo.getAssistantPatientGroupId(), ucAssistantGroupIdMap);
//                    return ucAssistantId;
//            }
//            if (checkGroupId(extraInfo.getDoctorPatientGroupId()) && groupSet.contains(extraInfo.getDoctorPatientGroupId())) {
//                    addUcAssistantIdGroupId(ucAssistantId, extraInfo.getDoctorPatientGroupId(), ucAssistantGroupIdMap);
//                    return ucAssistantId;
//            }
//        }
//        return null;
//    }
//
//    /**
//     *
//     * @param ucAssistantWorkOrderNumMap 当前坐班状态的健管和对应的工单数
//     * @param ucAssistantGroupIdMap 全部可用健管 已有群组列表
//     * @param workOrderLimit 工单处理上限数量
//     * @param workorderInfo 工单信息
//     * @return 已分配的工单
//     */
//    private WorkorderInfo allocateAssistantByWork(Map<Long, Integer> ucAssistantWorkOrderNumMap, Map<Long, Set<String>> ucAssistantGroupIdMap,
//                                         Integer workOrderLimit, WorkorderInfo workorderInfo) {
//        Long ucAssistantId=allotByGroupId(workorderInfo, ucAssistantGroupIdMap);
//        if(ucAssistantId!=null){
//            //添加医助工单数
//            addWorkOrderNum(ucAssistantId, ucAssistantWorkOrderNumMap);
//            boolean isOnDuty=ucAssistantWorkOrderNumMap.get(ucAssistantId)!=null;
//            return updateDaWorkOrderEntity(workorderInfo,ucAssistantId,isOnDuty);
//        }
//        if(ucAssistantWorkOrderNumMap.size()==0){
//            log.info("没有可分配医生助手");
//            return null;
//        }
//        ucAssistantId=allotByOnDutyUcAssistantId(workorderInfo, ucAssistantGroupIdMap,
//                ucAssistantWorkOrderNumMap,workOrderLimit);
//        log.info("分配完成:医助id=" + ucAssistantId);
//        if(ucAssistantId!=null){
//            //添加医助工单数
//            addWorkOrderNum(ucAssistantId, ucAssistantWorkOrderNumMap);
//            boolean isOnDuty=ucAssistantWorkOrderNumMap.get(ucAssistantId)!=null;
//            return updateDaWorkOrderEntity(workorderInfo,ucAssistantId,isOnDuty);
//        }
//        return null;
//    }
//
//    /**
//     * 获取可分配任务的医生助手id, 分配工单
//     *
//     * @param ucAssistantWorkOrderNumMap      key ：医生助手id，value ：工单数
//     * @return 分配人id
//     */
//    private Long allotByOnDutyUcAssistantId(WorkorderInfo workorderInfo,
//                                                             Map<Long, Set<String>> ucAssistantGroupIdMap,
//                                                             Map<Long, Integer> ucAssistantWorkOrderNumMap,
//                                                             Integer workOrderLimit) {
//        String extraInfoString=workorderInfo.getExtraInfo();
//        HealthExtraInfo extraInfo=JSONObject.parseObject(extraInfoString,HealthExtraInfo.class);
//
//        Map<Long, Integer> valueResult = sortNum(ucAssistantWorkOrderNumMap);
//        for (Long ucAssistantId : valueResult.keySet()) {
//            if (workOrderLimit > valueResult.get(ucAssistantId)) {
//                if(extraInfo==null){
//                    return ucAssistantId;
//                }
//                addUcAssistantIdGroupId(ucAssistantId, extraInfo.getAssistantPatientGroupId(), ucAssistantGroupIdMap);
//                addUcAssistantIdGroupId(ucAssistantId, extraInfo.getDoctorPatientGroupId(), ucAssistantGroupIdMap);
//                return ucAssistantId;
//            }
//        }
//        return null;
//    }
//
//    /**
//     * 排序 value
//     *
//     * @param ucAssistantWorkOrderNumMap <医助id-工单数>
//     * @return 排序值
//     */
//    private Map<Long, Integer> sortNum(Map<Long, Integer> ucAssistantWorkOrderNumMap) {
//        Map<Long, Integer> valueResult = new LinkedHashMap<>();
//        for (Long aLong : ucAssistantWorkOrderNumMap.keySet()) {
//            if (Objects.equals(ucAssistantWorkOrderNumMap.get(aLong), null)) {
//                ucAssistantWorkOrderNumMap.put(aLong, 0);
//            }
//        }
//        ucAssistantWorkOrderNumMap.entrySet().stream()
//                .sorted(Map.Entry.comparingByValue())
//                .forEachOrdered(b -> valueResult.put(b.getKey(), b.getValue()));
//        return valueResult;
//    }
//
//    /**
//     * 工单数 + 1
//     *
//     * @param ucAssistantId 医助id
//     * @param ucAssistantWorkOrderNumMap 健管和对应的工单数
//     */
//    private void addWorkOrderNum(Long ucAssistantId, Map<Long, Integer> ucAssistantWorkOrderNumMap) {
//        if (ucAssistantWorkOrderNumMap.isEmpty()) {
//            return ;
//        }
//        if (ucAssistantWorkOrderNumMap.containsKey(ucAssistantId)) {
//            if (Objects.equals(ucAssistantWorkOrderNumMap.get(ucAssistantId), null)) {
//                ucAssistantWorkOrderNumMap.put(ucAssistantId, 1);
//            } else {
//                ucAssistantWorkOrderNumMap.put(ucAssistantId, ucAssistantWorkOrderNumMap.get(ucAssistantId) + 1);
//            }
//        }
//    }
//
//    /**
//     * 群组id是否有效
//     * @param groupId 群id
//     * @return 有效
//     */
//    private Boolean checkGroupId(String groupId){
//        return StringUtils.isNotBlank(groupId) && !Objects.equals("0", groupId);
//
//    }
//
//    /**
//     * 同一批 GroupId 相同需要分配到同一组
//     *
//     * @param ucAssistantId 医助id
//     * @param groupId 组id
//     * @param ucAssistantGroupIdMap 医助已有群id
//     */
//    private void addUcAssistantIdGroupId(Long ucAssistantId, String groupId, Map<Long, Set<String>> ucAssistantGroupIdMap) {
//        if (!checkGroupId(groupId)) {
//            return ;
//        }
//        if (ucAssistantGroupIdMap.containsKey(ucAssistantId)) {
//            ucAssistantGroupIdMap.get(ucAssistantId).add(groupId);
//        } else {
//            Set<String> groupSet = new HashSet<>();
//            groupSet.add(groupId);
//            ucAssistantGroupIdMap.put(ucAssistantId, groupSet);
//        }
//    }
//
//    /**
//     * 添加工单处理人，修改工单状态
//     *
//     * @param workorderInfo 工单信息
//     * @param ucAssistantId 健管id
//     * @param isOnDuty 是否坐班中
//     * @return 工单信息
//     */
//    private WorkorderInfo updateDaWorkOrderEntity(WorkorderInfo workorderInfo, Long ucAssistantId,Boolean isOnDuty) {
//        workorderInfo.setBelongUserId(ucAssistantId);
//        if(isOnDuty){
//            workorderInfo.setState(WorkOrderState.PENDING.getCode());
//            workorderInfo.setStartTime(LocalDateTime.now());
//        }else {
//            workorderInfo.setStartTime(LocalDateTime.of(1970, 1, 1, 0, 0, 0));
//        }
//        return workorderInfo;
//    }
//}
