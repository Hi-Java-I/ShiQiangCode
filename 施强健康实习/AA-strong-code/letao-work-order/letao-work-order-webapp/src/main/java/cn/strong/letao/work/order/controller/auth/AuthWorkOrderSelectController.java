package cn.strong.letao.work.order.controller.auth;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.facade.AuthWorkOrderSelectFacade;
import cn.strong.letao.work.order.model.response.auth.AuthContentResponse;
import cn.strong.letao.work.order.model.response.auth.SelectAuthWorkOrderResponse;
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
 * 工单处理流程查询控制器
 * 
 * @author Mars
 * @date 2022/10/24 18:18
 */
@Api(tags = "用户工单查询")
@RestController
@RequestMapping("/auth/work-order")
public class AuthWorkOrderSelectController {
    @Resource
    private AuthWorkOrderSelectFacade authWorkOrderSelectFacade;

    @GetMapping("/process")
    @ApiOperation("查询用户工单的处理流程")
    public Result<List<AuthContentResponse>> selectWorkOrderProcessRecord(Long workOrderId, @ApiIgnore @CurrentUser BaseUserInfo userInfo) {
        return Result.ok(authWorkOrderSelectFacade.selectWorkOrderProcessRecord(workOrderId, userInfo));
    }

    @ApiOperation("查询用户工单详情")
    @GetMapping("/detail")
    public Result<SelectAuthWorkOrderResponse> selectWorkOrderDetail(Long workOrderId, @ApiIgnore @CurrentUser BaseUserInfo userInfo) {
        return Result.ok(authWorkOrderSelectFacade.selectWorkOrderDetail(workOrderId, userInfo));
    }
}
