package cn.strong.letao.work.task.controller;

import cn.strong.common.base.Result;
import cn.strong.letao.work.task.facade.TaskQueryFacade;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author 张敏
 * @date 2024-04-10 14:31
 */
@Api(tags = "用户任务")
@RestController
@RequestMapping("/api/user/task/query")
public class UserTaskQueryController {

    @Resource
    private TaskQueryFacade taskQueryFacade;

    /**
     *
     * @param userId userId
     * @param type @See TagTypeEnum
     * @return countNum
     */
    @ApiOperation("提供查询用户未处理个数接口")
    @GetMapping("/queryUnprocessedNum")
    public Result<Long> queryUnprocessedNum(@RequestParam("userId") Long userId,
                                            @RequestParam("type") Integer type) {
        Long countNum = taskQueryFacade.queryUnprocessedNum(userId,type);
        return Result.ok(countNum);
    }

}
