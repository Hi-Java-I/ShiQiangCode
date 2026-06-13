package cn.strong.letao.work.order.controller.prviatechat;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.facade.PrivateChatWorkOrderSelectFacade;
import cn.strong.letao.work.order.model.response.privatechat.PrivateChatContentResponse;
import cn.strong.letao.work.order.model.response.privatechat.SelectPrivateChatWorkOrderResponse;
import cn.strong.model.auth.BaseUserInfo;
import cn.strong.user.auth.parser.annotation.CurrentUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import java.util.List;

/**
 * 私聊工单处理流程查询控制器
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/12 17:52.
 */
@Api(tags = "私聊工单查询")
@RestController
@RequestMapping("/auth/work-order/private-chat")
public class PrivateChatWorkOrderSelectController {
    @Resource
    private PrivateChatWorkOrderSelectFacade privateChatWorkOrderSelectFacade;
    @GetMapping("/process")
    @ApiOperation("查询私聊工单的处理流程")
    public Result<List<PrivateChatContentResponse>> selectWorkOrderProcessRecord(Long workOrderId, @ApiIgnore @CurrentUser BaseUserInfo userInfo) {
        return Result.ok(privateChatWorkOrderSelectFacade.selectPrivateChatWorkOrderProcess(workOrderId, userInfo));
    }

    @ApiOperation("查询私聊工单工单详情")
    @GetMapping("/detail")
    public Result<SelectPrivateChatWorkOrderResponse> selectWorkOrderDetail(Long workOrderId, @ApiIgnore @CurrentUser BaseUserInfo userInfo) {
        return Result.ok(privateChatWorkOrderSelectFacade.selectWorkOrderDetail(workOrderId, userInfo));
    }
}
