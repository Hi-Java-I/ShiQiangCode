package cn.strong.letao.work.order.service;

import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.SpringBootTests;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.FollUpCoincideEventReq;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderReq;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.Set;


/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2021/6/21 17:22.
 */
class ExampleServiceTest extends SpringBootTests {
    @Test
    @DisplayName("测试样例")
    void test1() {
        System.out.println("test for letao-work-order");
    }

    @Resource
    private WorkorderInfoService workorderInfoService;

    @Test
    void test(){
        Set<Integer> stateSet=new HashSet<>();
        stateSet.add(WorkOrderState.PENDING.getCode());
        stateSet.add(WorkOrderState.DOING.getCode());

        System.out.println(workorderInfoService.getWorkOrderCountByUserId(6026931L, 6028215L,stateSet,null,null));
    }

    @Test
    void sendCreateBdWorkOrderTodo(){
        WorkorderInfo update = new WorkorderInfo();
        update.setId(1554435596820435145L);
        update.setState(WorkOrderState.DOING.getCode());
        workorderInfoService.updateById(update);
    }

    @Test
    void queryByAssistant() {
        QueryWorkOrderReq workOrderReq = new QueryWorkOrderReq();
        workOrderReq.setUcDoctorId(6041689L);
        workOrderReq.setUcPatientId(6028215L);
        workorderInfoService.queryByAssistant(workOrderReq);
    }

    @Test
    void testReq(){
        FollUpCoincideEventReq req = new FollUpCoincideEventReq();
        req.setEventName("事件名称");
        req.setTenantId(1);
        req.setRequestId(1L);
        req.setPriority(10);
        req.setTitle("李四医生的患者给您发了一条消息，待回复患者");
        req.setSource(1);
        req.setRemark("这是一个工单备注");
        HealthExtraInfo extraInfo = new HealthExtraInfo();
        extraInfo.setUcPatientId(1L);
        extraInfo.setUcPatientName("患者姓名");
        extraInfo.setUcDoctorId(2L);
        extraInfo.setUcDoctorName("医生姓名");
        extraInfo.setUcBDId(3L);
        extraInfo.setUcBDName("BD姓名");
        extraInfo.setTransferFlag(0);
        req.setExtraInfo(extraInfo);

        System.out.println(JsonUtils.toJSONString(req));
    }

}
