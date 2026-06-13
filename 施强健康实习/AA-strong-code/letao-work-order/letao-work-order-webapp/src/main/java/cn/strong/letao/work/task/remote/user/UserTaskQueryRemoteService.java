package cn.strong.letao.work.task.remote.user;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.remote.api.user.UserTaskQueryRemoteApi;
import cn.strong.letao.work.task.facade.TaskQueryFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author 张敏
 * @date 2024-04-12 11:44
 */
@RestController
@Slf4j
public class UserTaskQueryRemoteService implements UserTaskQueryRemoteApi {

    @Resource
    private TaskQueryFacade taskQueryFacade;

    @Override
    public Result<Long> queryUnprocessedNum(Long userId, Integer type) {
        log.info("UserTaskQueryRemoteService#queryUnprocessedNum id:{} , type:{}", userId, type);
        Long unprocessedNum = taskQueryFacade.queryUnprocessedNum(userId, type);
        return Result.ok(unprocessedNum);
    }


}
