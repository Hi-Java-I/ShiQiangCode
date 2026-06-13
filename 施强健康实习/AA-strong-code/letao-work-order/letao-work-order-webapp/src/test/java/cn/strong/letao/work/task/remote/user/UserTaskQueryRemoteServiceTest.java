package cn.strong.letao.work.task.remote.user;

import cn.strong.letao.work.SpringBootTests;
import cn.strong.letao.work.task.facade.TaskQueryFacade;
import org.junit.jupiter.api.Test;

import javax.annotation.Resource;

/**
 * @author 张敏
 * @date 2024-04-12 11:49
 */
public class UserTaskQueryRemoteServiceTest extends SpringBootTests {

    @Resource
    private TaskQueryFacade taskQueryFacade;

    @Test
    public void testQueryUnprocessedNum() {
        Long unprocessedNum = taskQueryFacade.queryUnprocessedNum(203004L, 1);
        Long unprocessedNum2 = taskQueryFacade.queryUnprocessedNum(203004L, 2);
        int i = 0;
    }


}
