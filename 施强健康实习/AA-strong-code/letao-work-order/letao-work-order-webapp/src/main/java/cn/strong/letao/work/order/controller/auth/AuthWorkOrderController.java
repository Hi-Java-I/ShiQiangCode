package cn.strong.letao.work.order.controller.auth;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.facade.WorkOrderFacade;
import cn.strong.letao.work.order.model.request.order.WorkOrderExpireReq;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author Mars
 * @date 2022/10/8 19:01
 */
@RestController
@RequestMapping("/auth/work-order")
@Api(tags = "标准化工单处理API")
@Slf4j
public class AuthWorkOrderController {

    @Resource
    private WorkOrderFacade workOrderFacade;

    @ApiOperation("过期工单")
    @PostMapping("/expire")
    public Result<Boolean> expire(@Validated @RequestBody WorkOrderExpireReq workOrderExpireReq) {
        return Result.ok(workOrderFacade.expire(workOrderExpireReq));
    }

}
