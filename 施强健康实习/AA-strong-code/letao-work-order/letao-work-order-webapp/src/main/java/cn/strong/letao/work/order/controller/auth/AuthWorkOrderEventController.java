package cn.strong.letao.work.order.controller.auth;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.service.WorkOrderService;
import cn.strong.model.auth.BaseUserInfo;
import cn.strong.user.auth.parser.annotation.CurrentUser;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;

/**
 * @author Mars
 * @date 2022/11/18 16:45
 */
@Api(tags = "用户工单事件处理")
@RestController
@RequestMapping("/auth/workOrder/event")
public class AuthWorkOrderEventController {

    @Resource
    private WorkOrderService workOrderService;

    @PostMapping
    public Result syncEvent(@RequestBody JSONObject request, @ApiIgnore @CurrentUser BaseUserInfo userInfo){
        return Result.ok(workOrderService.eventHandler(request, userInfo));
    }

}
