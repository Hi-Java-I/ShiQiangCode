package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.feign.pro.ThirdPartyClientPlus;
import com.drstrong.health.assistant.model.request.bonus.BonusRequest;
import com.drstrong.health.assistant.model.response.bonus.BonusResponse;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.followup.request.OrgConfigRequest;
import com.drstrong.health.third.party.model.followup.response.OrgConfigByValueResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/inner")
public class AdminUserController {
    @Resource
    private ThirdPartyClientPlus thirdPartyClientPlus;

    @PostMapping("/admin/user")
    public Result<OrgConfigByValueResponse> getOrgConfigByValue(@RequestBody OrgConfigRequest request) {
       return Result.success(thirdPartyClientPlus.getOrgConfigByValue(request));
    }


}
