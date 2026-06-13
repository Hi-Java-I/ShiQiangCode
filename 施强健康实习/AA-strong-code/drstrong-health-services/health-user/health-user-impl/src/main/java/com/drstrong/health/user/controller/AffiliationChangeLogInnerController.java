package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.AffiliationChangeLogInnerFacade;
import com.drstrong.health.user.dto.request.AffiliationChangeRequest;
import com.drstrong.health.user.dto.request.InitprojectAffiliationRequest;
import com.drstrong.health.user.service.log.AffiliationChangeLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@Api(tags = "归属关系变更日志")
@RequestMapping("/inner/affiliationChangeLog")
public class AffiliationChangeLogInnerController implements AffiliationChangeLogInnerFacade {

    @Resource
    private AffiliationChangeLogService affiliationChangeLogService;

    @PostMapping({"/initProjectLogAffiliation"})
    @ApiOperation("初始化归属关系日志-项目")
    public Result<String> initProjectLogAffiliation(@RequestBody InitprojectAffiliationRequest request) {
        return Result.success(affiliationChangeLogService.initProjectLogAffiliation(request));
    }

    @Override
    public Result<Void> logAffiliationChange(AffiliationChangeRequest request) {
        List<AffiliationChangeRequest> list = new ArrayList<>();
        list.add(request);
        affiliationChangeLogService.batchLogAffiliationChange(list);
        return Result.success();
    }

    @Override
    public Result<Void> batchLogAffiliationChange(List<AffiliationChangeRequest> request) {
        affiliationChangeLogService.batchLogAffiliationChange(request);
        return Result.success();
    }
}
