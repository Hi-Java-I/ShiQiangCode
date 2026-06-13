package cn.strong.letao.work.task.controller;

import cn.strong.common.base.Result;
import cn.strong.letao.work.SpringBootTests;
import cn.strong.model.auth.BaseUserInfo;
import com.alibaba.fastjson.JSON;
import javax.annotation.Resource;
import org.junit.jupiter.api.Test;

class TaskAuthQueryControllerTest extends SpringBootTests {

    @Resource
    private TaskAuthQueryController taskAuthQueryController;

    @Test
    void getToDoCount() {
//        BaseUserInfo baseUserInfo = new BaseUserInfo();
//        baseUserInfo.setUserId(787873L);
//        Result<Long> result = taskAuthQueryController.getToDoCount(19, baseUserInfo);
//        System.out.println(JSON.toJSON(result));

        BaseUserInfo baseUserInfo = new BaseUserInfo();
        baseUserInfo.setUserId(787873L);
        Result<Long> result = taskAuthQueryController.getToDoCount(null, baseUserInfo);
        System.out.println(JSON.toJSON(result));
    }
}