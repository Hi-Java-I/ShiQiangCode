package cn.strong.letao.work.task.facade;

import cn.strong.letao.work.SpringBootTests;
import cn.strong.letao.work.order.model.request.task.GetScheduleListReq;
import cn.strong.letao.work.order.model.response.ScheduleListResp;
import cn.strong.letao.work.order.model.response.task.ScheduledDateListResp;
import cn.strong.letao.work.order.model.response.task.ToDoTaskResp;
import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.Test;

import javax.annotation.Resource;
import java.time.LocalDateTime;

/**
 * @Classname LekeScheduleFacadeTest
 * @Description TODO
 * @Date 2025/7/30 10:10
 * @Created by Liangjie
 */
public class LekeScheduleFacadeTest extends SpringBootTests {

    @Resource
    private LekeScheduleFacade lekeScheduleFacade;

    private GetScheduleListReq getReq(Long roleId) {
        GetScheduleListReq getReq = new GetScheduleListReq();
        getReq.setUserId(1395153L);
        getReq.setRoleId(roleId);
        LocalDateTime startDate = LocalDateTime.of(2025, 6, 9, 23, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2025, 8, 29, 0, 0, 0);
        getReq.setStartTime(startDate);
        getReq.setEndTime(endDate);
        return getReq;
    }

    @Test
    public void getScheduledIsExistTest() {
        GetScheduleListReq req = getReq(101L);
        ScheduledDateListResp scheduledIsExist = lekeScheduleFacade.getScheduledIsExist(req);
        System.out.println(JSON.toJSONString(scheduledIsExist));
    }


    @Test
    public void getAllScheduleListTest() {
        GetScheduleListReq req = getReq(101L);
        ScheduleListResp allScheduleList = lekeScheduleFacade.getAllScheduleList(req);
        System.out.println(JSON.toJSONString(allScheduleList));
    }

    @Test
    public void test_getToDoTask() {
        Long id = -5319244L;
        Long roleId = 101L;
        ToDoTaskResp toDoTask = lekeScheduleFacade.getToDoTask(id, roleId);
        System.out.println("toDoTask = " + toDoTask);
    }
}
