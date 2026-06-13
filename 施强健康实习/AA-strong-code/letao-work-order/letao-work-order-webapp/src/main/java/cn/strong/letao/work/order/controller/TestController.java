package cn.strong.letao.work.order.controller;

import cn.strong.letao.work.order.core.overdueEventHandler.OverdueEventHandler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@ConditionalOnProperty(value = "order.test.flag")
@RequestMapping("/test")
public class TestController {
//    @Resource
//    private GlobalCommonEventHandler globalCommonEventHandler;
//    @Resource
//    private BuildRecordCreateEventHandler buildRecordCreateEventHandler;
//    @Resource
//    UserSelectFacade userSelectFacade;
//    @Resource
//    OverdueJob overdueJob;
//    @Resource
//    HealthDistributeJob healthDistributeJob;
//    @Resource
//    OvertimeInvalidJob overtimeInvalidJob;
//    @Resource
//    HealthDoctorAssistantClient healthDoctorAssistantClient;
//    @Resource
//    WorkOrderService workOrderService;
    @Resource
    OverdueEventHandler overdueEventHandler;
//    @Resource
//    P2pOverdueJob p2pOverdueJob;
//    @Resource
//    ToBePayOverdueEventHandler toBePayOverdueEventHandler;
//    @Resource
//    ToBePayOverDueJob toBePayOverDueJob;
//    @Resource
//    BuildRecordOverdueJob buildRecordOverDueJob;
//    @DubboReference
//    protected StructureRemoteApi structureRemoteApi;
//
//    /**
//     * 测试消息发送
//     */
//    @GetMapping("/sendMessage")
//    public Result sendMessage(){
//        //BD账号3040269，， erp号： 14016876
//        WorkorderInfo info=new WorkorderInfo();
//        info.setId(System.currentTimeMillis());
//        Long userId=userSelectFacade.selectUserInfoByErpStaffSn("14016876").getUserId();
//        info.setBelongUserId(userId);
//
//        HealthExtraInfo extraInfo=new HealthExtraInfo();
//        extraInfo.setUcPatientName("测试患者姓名");
//        extraInfo.setUcPatientId(1001L);
//        extraInfo.setUcDoctorId(1111L);
//
//        buildRecordCreateEventHandler.sendCreateBdWorkOrderTodo(info);
//        return Result.ok();
//    }
//
//    @GetMapping("/overdue")
//    public void allocate(){
//        overdueJob.executeInternal("");
//    }
//    @GetMapping("/overdue/buildRecord")
//    public void buildRecord(){
//        buildRecordOverDueJob.executeInternal("");
//    }
    @GetMapping("/overdueOne")
    public String overdueOne(Long workOrderId){
        overdueEventHandler.testOverdue(workOrderId);
        return "success";
    }
//    @GetMapping("/toBePayOverDueJob")
//    public void toBePayOverDueJob(){
//        toBePayOverDueJob.executeInternal("");
//    }
//
//    @GetMapping("/distribute")
//    public String distribute(){
//        healthDistributeJob.executeInternal("");
//        return "success";
//    }
//
//    @GetMapping("/distribute/query")
//    public Object distributeQuery(){
//        JSONObject jsonObject=healthDoctorAssistantClient.queryAllocateInfo();
//        System.out.println(jsonObject);
//        return jsonObject;
//    }
//
//    @GetMapping("/doctor/black")
//    public Object black(){
//        JSONObject jsonObject=healthDoctorAssistantClient.doctorBlackList();
//        List<Long> list= (List<Long>) jsonObject.get("data");
//        System.out.println(list);
//        return list;
//    }
//    @GetMapping("/distribute/send")
//    public void distributeSend(){
//        List<String> erpIdList=new ArrayList<>();
//        erpIdList.add("1");
//        JSONObject jsonObject=healthDoctorAssistantClient.sendAllocateWorkOrder(erpIdList);
//    }
//
//    @GetMapping("/invalid")
//    public void invalid(){
//        overtimeInvalidJob.executeInternal("");
//    }
//
//    @GetMapping("/queryUserId")
//    public Result<Long> queryUserId(String erpSn){
//        Long userId=userSelectFacade.selectUserInfoByErpStaffSn(erpSn).getUserId();
//        return Result.ok(userId);
//    }
//
//    @GetMapping("/queryLekeNo")
//    public Result<String> queryLekeNo(String erpSn){
//        String lekeNo = structureRemoteApi.getLekeNo(erpSn);
//        return Result.ok(lekeNo);
//    }
//
//    @PostMapping("/complete")
//    public void complete(@RequestBody CompleteEventReq completeEventReq){
//        JSONObject jsonObject=JSONObject.parseObject(JsonUtils.toJSONString(completeEventReq));
//        workOrderService.eventHandler(jsonObject);
//    }
//
//    @GetMapping("/p2pOverdue")
//    public void p2pOverdue(){
//        p2pOverdueJob.executeInternal("");
//    }
//
}
