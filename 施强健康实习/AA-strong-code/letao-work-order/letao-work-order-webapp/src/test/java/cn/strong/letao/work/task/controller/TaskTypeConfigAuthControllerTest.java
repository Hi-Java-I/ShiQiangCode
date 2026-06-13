package cn.strong.letao.work.task.controller;

import cn.strong.common.base.Result;
import cn.strong.letao.work.SpringBootTests;
import cn.strong.letao.work.order.model.response.task.TaskTypeConfigResp;
import cn.strong.model.auth.BaseUserInfo;
import com.alibaba.fastjson.JSON;
import java.util.List;
import javax.annotation.Resource;
import org.junit.jupiter.api.Test;

class TaskTypeConfigAuthControllerTest extends SpringBootTests {

    @Resource
    private TaskTypeConfigAuthController taskTypeConfigAuthController;

    @Test
    void getConfigTree() {
        String appId = "letao_202403211632085612";
        BaseUserInfo baseUserInfo = new BaseUserInfo();
        baseUserInfo.setUserId(787873L);
        Result<List<TaskTypeConfigResp>> result = taskTypeConfigAuthController.getConfigTree(1,appId, false, baseUserInfo);
        System.out.println(JSON.toJSON(result));
    }
}