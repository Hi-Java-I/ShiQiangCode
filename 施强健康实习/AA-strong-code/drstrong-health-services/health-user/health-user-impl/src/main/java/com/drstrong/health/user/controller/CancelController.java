package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.CancelFacade;
import com.drstrong.health.user.service.ucenter.UcCenterFactory;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/12/15 16:26
 */
@RestController
@RequestMapping("/user")
@Api(tags = "注销账号接口")
public class CancelController implements CancelFacade {

    @Resource
    private UcCenterFactory ucCenterFactory;

    @Override
    public Result<Void> cancel(Long ucUserId, Integer accountType) {
        ucCenterFactory.getServiceByAccountType(accountType).cancel(ucUserId);
        return Result.success();
    }

    @Override
    public Result<Void> recovery(Long ucUserId, Integer accountType) {
        ucCenterFactory.getServiceByAccountType(accountType).recovery(ucUserId);
        return Result.success();
    }
}
