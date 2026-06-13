package cn.strong.letao.work.task.facade;

import cn.strong.letao.work.SpringBootTests;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.response.task.PersonScheduleResp;
import cn.strong.letao.work.order.model.response.task.SelectTaskResp;
import cn.strong.model.auth.BaseUserInfo;
import org.junit.jupiter.api.Test;

import javax.annotation.Resource;

/**
 * @author 张敏
 * @date 2024-04-12 14:37
 */
public class TaskQueryFacadeTest  extends SpringBootTests {

    @Resource
    private TaskQueryFacade taskQueryFacade;

    @Test
    public void testQueryTaskById(){
        TaskAuthInfo taskAuthInfo = new TaskAuthInfo();
        taskAuthInfo.setOrgRootId(11201L);
        SelectTaskResp resp =  taskQueryFacade.queryTaskById(1554435596821981042L,taskAuthInfo);
        int i = 0;
    }

    @Test
    public void testGetScheduleInfo() {
        BaseUserInfo baseUserInfo = new BaseUserInfo();
        baseUserInfo.setUserId(1L);

        PersonScheduleResp resp = taskQueryFacade.getScheduleInfo(1554435596821992030L,baseUserInfo);

        int i = 0;
    }

    @Test
    public void testGetScheduleInfoV1() {
        BaseUserInfo baseUserInfo = new BaseUserInfo();
        baseUserInfo.setUserId(1L);

        PersonScheduleResp resp = taskQueryFacade.getScheduleInfoV1(1554435596821992030L,baseUserInfo);

        int i = 0;
    }

    @Test
    public void testGetScheduleCount() {
        BaseUserInfo baseUserInfo = new BaseUserInfo();
        baseUserInfo.setUserId(203004L);

        Integer resp = taskQueryFacade.getScheduleCount(baseUserInfo,null);
        int i = 0;
    }
}
