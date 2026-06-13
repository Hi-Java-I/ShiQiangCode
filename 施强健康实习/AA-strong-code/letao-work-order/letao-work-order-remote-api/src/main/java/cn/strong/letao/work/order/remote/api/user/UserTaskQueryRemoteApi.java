package cn.strong.letao.work.order.remote.api.user;

import cn.strong.common.base.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author 张敏
 * @date 2024-04-12 11:30
 */
@FeignClient(name = "letao-work-order", url = "${task-center.api.url:}", contextId = "userTaskQueryRemoteApi")
@RequestMapping("/inner/user/task/query")
public interface UserTaskQueryRemoteApi {

    /**
     * @param userId 用户id
     * @param type TagTypeEnum 任务类型
     * @return countNum
     */
    @PostMapping("/queryUnprocessedNum")
    Result<Long> queryUnprocessedNum(@RequestParam("userId") Long userId, @RequestParam("type") Integer type);

}
