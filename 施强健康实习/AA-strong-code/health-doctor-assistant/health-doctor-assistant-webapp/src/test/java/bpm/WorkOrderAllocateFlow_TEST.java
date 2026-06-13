package bpm;

import com.alibaba.compileflow.engine.ProcessEngine;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.api.Assert;
import com.drstrong.health.assistant.DoctorAssistantSpringBootApplication;
import com.drstrong.health.assistant.bo.WorkOrderAllocateBo;
import com.drstrong.health.assistant.constant.AiSceneConstant;
import com.drstrong.health.assistant.entity.DaWorkOrderEntity;
import junit.framework.TestCase;

import java.util.*;
import java.util.concurrent.TimeUnit;

import org.junit.Test;

import com.alibaba.compileflow.engine.ProcessEngineFactory;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = DoctorAssistantSpringBootApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class WorkOrderAllocateFlow_TEST extends TestCase {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Test
    public void testProcess1() throws Exception {
        redisTemplate.opsForValue().set(String.format(AiSceneConstant.PRE_WAIT_BUY_WORK_ORDER_CHAT_SUMMARY_NAVIGATION, "691fcc0e96284e754371540b"), 1, 3, TimeUnit.DAYS);
    }

    /**
     * 测试医助/测试医助
     */
    @Test
    public void testProcess() throws Exception {
        String code = "bpm.workOrderAllocate";
        ProcessEngine engine = ProcessEngineFactory.getProcessEngine();
        System.out.println(engine.getJavaCode(code));
        Map<String, Object> context = new HashMap<String, Object>();
        DaWorkOrderEntity daWorkOrderEntity = getDaWorkOrderEntity();
        context.put("daWorkOrderEntity", daWorkOrderEntity);
        context.put("whiteDoctorMap", getwhiteDoctorMap());
        context.put("ucAssistantGroupIdMap", getUcAssistantGroupIdMap());

        List<DaWorkOrderEntity> pendingList = new ArrayList<>();
        context.put("pendingList", pendingList);
        Map<Long, Integer> ucAssistantWorkOrderNumMap = getUcAssistantWorkOrderNumMap();
        context.put("ucAssistantWorkOrderNumMap", ucAssistantWorkOrderNumMap);
        context.put("allocatableUcAssistantIdList", getallocatableUcAssistantIdList());
        context.put("testAllocatableAssistantIdList", gettestAllocatableAssistantIdList());
        Map<Long, Integer> testAssistantWorkOrderNumMap = gettestAssistantWorkOrderNumMap();
        context.put("testAssistantWorkOrderNumMap", testAssistantWorkOrderNumMap);
        context.put("doctorBindingBdMap", getdoctorBindingBdMap());
        context.put("assistantBdStatusMap", getassistantBdStatusMap());
        try {
            System.out.println(engine.execute(code, context));
            System.out.println(JSON.toJSON(daWorkOrderEntity));
        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail(e.getMessage());
        }
    }

    /**
     * 测试医助/测试医助--批量工单
     */
    @Test
    public void testProcess2() throws Exception {
        //已分配工单
        List<DaWorkOrderEntity> pendingList = new ArrayList<>();
        //医助--已有工单数
        Map<Long, Integer> ucAssistantWorkOrderNumMap = getUcAssistantWorkOrderNumMap();
        //测试医助--已有工单数
        Map<Long, Integer> testAssistantWorkOrderNumMap = gettestAssistantWorkOrderNumMap();
        //医助/测试医助  已有群id
        Map<Long, Set<String>> getUcAssistantGroupIdMap=getUcAssistantGroupIdMap();
        String code = "bpm.workOrderAllocate";
        ProcessEngine engine = ProcessEngineFactory.getProcessEngine();
        List<DaWorkOrderEntity> list=getDaWorkOrderEntityList();
        for(DaWorkOrderEntity daWorkOrderEntity:list){
            Map<String, Object> context = new HashMap<String, Object>();
            context.put("daWorkOrderEntity", daWorkOrderEntity);
            context.put("whiteDoctorMap", getwhiteDoctorMap());
            context.put("ucAssistantGroupIdMap", getUcAssistantGroupIdMap);
            context.put("pendingList", pendingList);
            context.put("ucAssistantWorkOrderNumMap", ucAssistantWorkOrderNumMap);
            context.put("allocatableUcAssistantIdList", getallocatableUcAssistantIdList());
            context.put("testAllocatableAssistantIdList", gettestAllocatableAssistantIdList());
            context.put("testAssistantWorkOrderNumMap", testAssistantWorkOrderNumMap);
            context.put("doctorBindingBdMap", getdoctorBindingBdMap());
            context.put("assistantBdStatusMap", getassistantBdStatusMap());
            System.out.println(engine.execute(code, context));
            System.out.println("....................");
        }
    }

    /**
     * 测试医助/测试医助  销售医助
     */
    @Test
    public void testProcess3() throws Exception {
        //已分配工单
        List<DaWorkOrderEntity> pendingList = new ArrayList<>();
        WorkOrderAllocateBo workOrderAllocateBo=createWorkOrderAllocateBo();
        String code = "bpm.workOrderAllocate";
        ProcessEngine engine = ProcessEngineFactory.getProcessEngine();
        List<DaWorkOrderEntity> list=getDaWorkOrderEntityList();
        Integer workOrderLimit=20;
        for(DaWorkOrderEntity daWorkOrderEntity:list){
            Map<String, Object> context = new HashMap<String, Object>();
            context.put("daWorkOrderEntity", daWorkOrderEntity);
            context.put("whiteDoctorMap", workOrderAllocateBo.getWhiteDoctorMap());
            context.put("ucAssistantGroupIdMap", workOrderAllocateBo.getUcAssistantGroupIdMap());
            context.put("testUcAssistantGroupIdMap", workOrderAllocateBo.getTestUcAssistantGroupIdMap());
            context.put("pendingList", pendingList);
            context.put("ucAssistantWorkOrderNumMap", workOrderAllocateBo.getAssistantWorkOrderNumMap());
            context.put("allocatableUcAssistantIdList", workOrderAllocateBo.getAllocatableAssistantIdList());
            context.put("testAllocatableAssistantIdList", workOrderAllocateBo.getTestAllocatableAssistantIdList());
            context.put("testAssistantWorkOrderNumMap", workOrderAllocateBo.getTestAssistantWorkOrderNumMap());
            context.put("doctorBindingBdMap", workOrderAllocateBo.getDoctorBindingBdMap());
            context.put("assistantBdStatusMap", workOrderAllocateBo.getAssistantBdStatusMap());
            context.put("workOrderLimit", workOrderLimit);
            System.out.println(engine.execute(code, context));
            System.out.println("....................");
        }
    }

    private WorkOrderAllocateBo createWorkOrderAllocateBo() {

        WorkOrderAllocateBo workOrderAllocateBo=new WorkOrderAllocateBo();
        workOrderAllocateBo.setWhiteDoctorMap(getwhiteDoctorMap());
        workOrderAllocateBo.setUcAssistantGroupIdMap(getUcAssistantGroupIdMap());
        workOrderAllocateBo.setAssistantWorkOrderNumMap(getUcAssistantWorkOrderNumMap());
        workOrderAllocateBo.setAllocatableAssistantIdList(getallocatableUcAssistantIdList());
        workOrderAllocateBo.setTestAssistantWorkOrderNumMap(gettestAssistantWorkOrderNumMap());
        workOrderAllocateBo.setTestAllocatableAssistantIdList(gettestAllocatableAssistantIdList());
        workOrderAllocateBo.setDoctorBindingBdMap(getdoctorBindingBdMap());
        workOrderAllocateBo.setAssistantBdStatusMap(getassistantBdStatusMap());
        return workOrderAllocateBo;
    }

    //测试医助-已分配数量
    private Map<Long, Integer> gettestAssistantWorkOrderNumMap() {
        Map<Long, Integer> map = new HashMap<>();
        map.put(102L, 0);
        return map;
    }

    //坐班中-测试医助
    private List<Long> gettestAllocatableAssistantIdList() {
        List<Long> list = new ArrayList<>();
        list.add(102L);
        return list;
    }

    //BD医助账号状态
    private Map<Long, Integer> getassistantBdStatusMap() {
        Map<Long, Integer> map=new HashMap<>();
        map.put(1001L,1);
        return map;
    }

    //医生绑定销售
    private Map<Long, Long> getdoctorBindingBdMap() {
        Map<Long, Long> map=new HashMap<>();
        map.put(3L,1001L);
        return map;
    }

    //坐班中医助
    private List<Long> getallocatableUcAssistantIdList() {
        List<Long> list = new ArrayList<>();
        list.add(101L);
        return list;
    }

    //医助已有工单数
    private Map<Long, Integer> getUcAssistantWorkOrderNumMap() {
        Map<Long, Integer> map = new HashMap<>();
        map.put(101L, 0);
        return map;
    }

    //医助已有群
    private Map<Long, Set<String>> getUcAssistantGroupIdMap() {
        //医助群主
        Set<String> stringSet = new HashSet<>();
//        stringSet.add("1000001");
//        stringSet.add("1000002");

        Map<Long, Set<String>> map = new HashMap<>();
        map.put(101L, stringSet);
        return map;
    }

    //医生白名单
    private Map<Long, Integer> getwhiteDoctorMap() {
        Map<Long, Integer> whiteDoctorMap = new HashMap<>();
        whiteDoctorMap.put(1L, 1);
        whiteDoctorMap.put(2L, 2);
        return whiteDoctorMap;
    }

    private DaWorkOrderEntity getDaWorkOrderEntity() {
        DaWorkOrderEntity daWorkOrderEntity = new DaWorkOrderEntity();
        daWorkOrderEntity.setDoctorId(1L);
        return daWorkOrderEntity;
    }

    private List<DaWorkOrderEntity> getDaWorkOrderEntityList() {
        List<DaWorkOrderEntity> list = new ArrayList<>();

        DaWorkOrderEntity daWorkOrderEntity = new DaWorkOrderEntity();
        daWorkOrderEntity.setId(1L);
        daWorkOrderEntity.setDoctorId(1L);
        daWorkOrderEntity.setDoctorPatientGroupId("10003");
        daWorkOrderEntity.setBusinessId("1231");

        DaWorkOrderEntity daWorkOrderEntity2 = new DaWorkOrderEntity();
        daWorkOrderEntity2.setId(2L);
        daWorkOrderEntity2.setDoctorId(1L);
        daWorkOrderEntity2.setDoctorPatientGroupId("10004");
        daWorkOrderEntity2.setBusinessId("1231");

        DaWorkOrderEntity e3 = new DaWorkOrderEntity();
        e3.setId(3L);
        e3.setDoctorId(2L);
        e3.setDoctorPatientGroupId("100005");
        e3.setBusinessId("1231");

        DaWorkOrderEntity e4 = new DaWorkOrderEntity();
        e4.setId(4L);
        e4.setDoctorId(2L);
        e4.setDoctorPatientGroupId("100006");
        e4.setBusinessId("1231");

        DaWorkOrderEntity bd5 = new DaWorkOrderEntity();
        bd5.setId(5L);
        bd5.setDoctorId(3L);
        bd5.setDoctorPatientGroupId("100007");
        bd5.setBusinessId("1231");

        DaWorkOrderEntity bd6 = new DaWorkOrderEntity();
        bd6.setId(6L);
        bd6.setDoctorId(3L);
        bd6.setDoctorPatientGroupId("100008");
        bd6.setBusinessId("1231");

        list.add(daWorkOrderEntity);
        list.add(daWorkOrderEntity2);
        list.add(e3);
        list.add(e4);
        list.add(bd5);
        list.add(bd6);
        return list;
    }

}