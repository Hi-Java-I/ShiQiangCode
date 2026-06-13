//package cn.strong.letao.work.order.core.privatechat.handler;
//
//import cn.strong.common.utils.JsonUtils;
//import cn.strong.letao.work.order.core.WorkOrderEvent;
//import cn.strong.letao.work.order.core.distributeEventHandler.HealthDistributeEventHandler;
//import cn.strong.letao.work.order.core.remote.HealthDoctorAssistantClient;
//import cn.strong.letao.work.order.facade.UserSelectFacade;
//import cn.strong.letao.work.order.model.WorkorderInfo;
//import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
//import cn.strong.letao.work.order.model.request.distribute.HealthWorkOrderAllocateDto;
//import cn.strong.letao.work.order.service.WorkorderInfoService;
//import com.alibaba.fastjson.JSONObject;
//import org.apache.rocketmq.spring.core.RocketMQTemplate;
//import org.junit.BeforeClass;
//import org.junit.Test;
//import org.mockito.Mockito;
//import org.mockito.internal.util.reflection.Whitebox;
//import org.springframework.messaging.Message;
//
//import java.util.*;
//
//
//public class HealthDistributeEventHandlerTest {
//
//    private static HealthDistributeEventHandler healthDistributeEventHandler=new HealthDistributeEventHandler();
//    private static RocketMQTemplate rocketMQTemplate;
//    private static WorkorderInfoService workorderInfoService;
//    private static UserSelectFacade userSelectFacade;
//    private static HealthDoctorAssistantClient healthDoctorAssistantClient;
//
//    @BeforeClass
//    public static void setup() {
//        rocketMQTemplate = Mockito.mock(RocketMQTemplate.class);
//        workorderInfoService = Mockito.mock(WorkorderInfoService.class);
//        userSelectFacade = Mockito.mock(UserSelectFacade.class);
//        healthDoctorAssistantClient = Mockito.mock(HealthDoctorAssistantClient.class);
//        Whitebox.setInternalState(healthDistributeEventHandler, "rocketMQTemplate", rocketMQTemplate);
//        Whitebox.setInternalState(healthDistributeEventHandler, "workorderInfoService", workorderInfoService);
//        Whitebox.setInternalState(healthDistributeEventHandler, "userSelectFacade", userSelectFacade);
//        Whitebox.setInternalState(healthDistributeEventHandler, "healthDoctorAssistantClient", healthDoctorAssistantClient);
//    }
//
//    @Test
//    public void Test(){
//        WorkOrderEvent<Object, Object> event=WorkOrderEvent.create("eventName");
//        Mockito.when(workorderInfoService.queryToBeAllocateWorkOrder(Mockito.any(),Mockito.any())).thenReturn(getWorkOrderList());
//        Mockito.when(userSelectFacade.getErpMapByErpSnList(Mockito.any())).thenReturn(getErpMap());
//        Mockito.when(workorderInfoService.queryOnDutyWorkOrderNum(Mockito.any())).thenReturn(getOnDutyWorkOrderNum());
//        Mockito.when(workorderInfoService.queryExistGroup(Mockito.any())).thenReturn(getExistGroup());
//        Mockito.when(workorderInfoService.updateBatchById(Mockito.any())).thenReturn(true);
//        Mockito.when(rocketMQTemplate.syncSend((String) Mockito.any(), (Message<?>) Mockito.any())).thenReturn(null);
//        Mockito.when(healthDoctorAssistantClient.queryAllocateInfo()).thenReturn(queryAllocateInfo());
//        healthDistributeEventHandler.handle(event);
//    }
//
//    private JSONObject queryAllocateInfo() {
//        HealthWorkOrderAllocateDto healthWorkOrderAllocateDto=new HealthWorkOrderAllocateDto();
//        //查询医生白名单类型<doctorId,类型>
//        Map<Long, Integer> whiteDoctorMap =new HashMap<>();
//        whiteDoctorMap.put(1L,1);
//        whiteDoctorMap.put(2L,2);
//
//        //可用医助列表--对应类型<erpId,类型>
//        Map<String, Integer> usableTypeMap=new HashMap<>();
//        usableTypeMap.put("1001",1);
//        usableTypeMap.put("1002",1);
//        usableTypeMap.put("1003",2);
//        usableTypeMap.put("1004",2);
//
//        //坐班中医助--对应类型<erpId,类型>
//        Map<String, Integer> onDutyTypeMap=new HashMap<>();
//        onDutyTypeMap.put("1001",1);
//        onDutyTypeMap.put("1003",2);
//
////        healthWorkOrderAllocateDto.setWhiteDoctorMap(whiteDoctorMap);
//        healthWorkOrderAllocateDto.setUsableTypeMap(usableTypeMap);
//        healthWorkOrderAllocateDto.setOnDutyTypeMap(onDutyTypeMap);
//        return JSONObject.parseObject(JsonUtils.toJSONString(healthWorkOrderAllocateDto));
//    }
//
//    private Map<Long, Set<String>> getExistGroup() {
//        Map<Long, Set<String>> map=new HashMap<>();
//        map.put(1001L,new HashSet<>());
//        map.put(1002L,new HashSet<>());
//        map.put(1003L,new HashSet<>());
//        map.put(1004L,new HashSet<>());
//        return map;
//    }
//
//    private Map<Long, Integer> getOnDutyWorkOrderNum() {
//        Map<Long, Integer> map=new HashMap<>();
//        map.put(1001L,0);
//        map.put(1003L,1);
//        return map;
//    }
//
//    private Map<String, Long> getErpMap() {
//        Map<String, Long> map=new HashMap<>();
//        map.put("1001",1001L);
//        map.put("1002",1002L);
//        map.put("1003",1003L);
//        map.put("1004",1004L);
//        return map;
//    }
//
//    private List<WorkorderInfo> getWorkOrderList() {
//        WorkorderInfo workorderInfo=new WorkorderInfo();
//        workorderInfo.setId(1L);
//        HealthExtraInfo healthExtraInfo=new HealthExtraInfo();
//        healthExtraInfo.setUcDoctorId(1L);
//        workorderInfo.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));
//
//        WorkorderInfo workorderInfo2=new WorkorderInfo();
//        workorderInfo2.setId(2L);
//        HealthExtraInfo healthExtraInfo2=new HealthExtraInfo();
//        healthExtraInfo2.setUcDoctorId(1L);
//        workorderInfo2.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo2));
//
//        WorkorderInfo workorderInfo3=new WorkorderInfo();
//        workorderInfo3.setId(3L);
//
//        HealthExtraInfo healthExtraInfo3=new HealthExtraInfo();
//        healthExtraInfo3.setUcDoctorId(1L);
//        workorderInfo3.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo3));
//
//        WorkorderInfo workorderInfo4=new WorkorderInfo();
//        workorderInfo4.setId(4L);
//        HealthExtraInfo healthExtraInfo4=new HealthExtraInfo();
//        healthExtraInfo4.setUcDoctorId(2L);
//        workorderInfo4.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo4));
//
//        WorkorderInfo workorderInfo5=new WorkorderInfo();
//        workorderInfo5.setId(5L);
//        HealthExtraInfo healthExtraInfo5=new HealthExtraInfo();
//        healthExtraInfo5.setUcDoctorId(2L);
//        workorderInfo5.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo5));
//
//        WorkorderInfo workorderInfo6=new WorkorderInfo();
//        workorderInfo6.setId(6L);
//        HealthExtraInfo healthExtraInfo6=new HealthExtraInfo();
//        healthExtraInfo6.setUcDoctorId(2L);
//        workorderInfo6.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo6));
//
//
//        List<WorkorderInfo> list=new ArrayList<>();
//        list.add(workorderInfo);
//        list.add(workorderInfo2);
//        list.add(workorderInfo3);
//        list.add(workorderInfo4);
//        list.add(workorderInfo5);
//        list.add(workorderInfo6);
//        return list;
//
//    }
//
//}
