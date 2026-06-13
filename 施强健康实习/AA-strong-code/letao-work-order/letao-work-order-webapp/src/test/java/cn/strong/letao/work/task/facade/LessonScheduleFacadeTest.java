package cn.strong.letao.work.task.facade;

import cn.strong.letao.work.SpringBootTests;
import cn.strong.letao.work.order.model.request.task.GetScheduleListReq;
import cn.strong.letao.work.order.model.response.task.ToDoTaskResp;
import org.junit.jupiter.api.Test;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

class LessonScheduleFacadeTest extends SpringBootTests {

    @Resource
    private LessonScheduleFacade lessonScheduleFacade;

    @Resource
    private LekeScheduleFacade lekeScheduleFacade;

    @Test
    void testGetTeacherScheduleList() {
        // Setup
        Long userId = 1321505L;
        LocalDateTime startDate = LocalDateTime.of(2025, 6, 30, 0, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2025, 7, 5, 0, 0, 0);

        // Run the test
        final List<ToDoTaskResp> result = lessonScheduleFacade.getTeacherScheduleList(userId, startDate, endDate);
        System.out.println("result = " + result);
    }

    @Test
    void testGetStudentScheduleList() {
        // Setup
        Long userId = 8759688L;
        LocalDateTime startDate = LocalDateTime.of(2025, 6, 30, 0, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2025, 7, 5, 0, 0, 0);

        // Run the test
        final List<ToDoTaskResp> result = lessonScheduleFacade.getStudentScheduleList(userId, startDate, endDate);
        System.out.println("result = " + result);
    }

    @Test
    void testGetTeacherSchedule() {
        // Setup
        Long courseSingleId = 6832899L;
        Long roleId = 101L;

        // Run the test
        ToDoTaskResp result = lessonScheduleFacade.getScheduleByCourseSingleId(courseSingleId, roleId);
        System.out.println("result = " + result);
    }

    @Test
    void testGetStudentSchedule() {
        // Setup
        Long courseSingleId = 6832899L;
        Long roleId = 100L;

        // Run the test
        ToDoTaskResp result = lessonScheduleFacade.getScheduleByCourseSingleId(courseSingleId, roleId);
        System.out.println("result = " + result);
    }

    @Test
    void testGetScheduleListFromInfra() {
        // Setup
        GetScheduleListReq req = new GetScheduleListReq();
        req.setUserId(6098444L);
        req.setStartTime(LocalDateTime.of(2025, 6, 30, 0, 0, 0));
        req.setEndTime(LocalDateTime.of(2025, 7, 6, 0, 0, 0));

        // Run the test
        List<ToDoTaskResp> scheduleList = lekeScheduleFacade.getScheduleListFromInfra(req);
        System.out.println("scheduleList = " + scheduleList);
    }
}
