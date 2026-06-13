package cn.strong.letao.work.order.controller.prviatechat;

import cn.strong.common.base.Result;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.PrivateChatWorkOrderEventType;
import cn.strong.letao.work.order.core.privatechat.Event;
import cn.strong.letao.work.order.core.privatechat.handler.BdManagerFinishWorkOrderEventHandler;
import cn.strong.letao.work.order.model.request.prviatechat.BdManagerFinishWorkOrderRequest;
import cn.strong.model.auth.BaseUserInfo;
import cn.strong.user.auth.parser.annotation.CurrentUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;

/**
 * 内部的私聊工单事件处理控制器
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/12 17:21.
 */
@RestController
@Api(tags = "私聊工单事件")
@RequestMapping("/auth/work-order/private-chat/internal")
public class InternalPrivateChatWorkOrderEventController {
    @Resource
    private BdManagerFinishWorkOrderEventHandler bdManagerFinishWorkOrderEventHandler;

    @PostMapping("/finish")
    @ApiOperation("BD抄送工单完成")
    public Result finish(@RequestBody BdManagerFinishWorkOrderRequest request, @ApiIgnore @CurrentUser BaseUserInfo userInfo) {
        Asserts.notNull(request);
        Asserts.isTrue(CollectionUtils.isNotEmpty(request.getWorkOrderIds()), "工单ID不能为空");
        request.setEventType(PrivateChatWorkOrderEventType.BD_MANAGER_FINISH_WORK_ORDER.getCode());
        request.setUserId(userInfo.getUserId());
        Event event = Event.create(request);
        bdManagerFinishWorkOrderEventHandler.handle(event);
        return Result.ok(event.response());
    }
}
