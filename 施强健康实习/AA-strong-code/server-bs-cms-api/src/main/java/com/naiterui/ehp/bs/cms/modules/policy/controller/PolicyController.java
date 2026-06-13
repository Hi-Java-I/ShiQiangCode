package com.naiterui.ehp.bs.cms.modules.policy.controller;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.request.policy.CommonPolicyActionsRequest;
import com.drstrong.health.finance.model.response.policy.CommonPolicyActionsResponse;
import com.drstrong.health.finance.model.response.policy.SkuCodePolicyDetailResponse;
import com.naiterui.ehp.bs.cms.modules.policy.remote.FinanceFeignPlus;
import com.naiterui.ehp.bs.cms.modules.policy.response.SimpleSkuCodePolicyDetailResponse;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author andy
 * @CDate 2024/11/20
 */
@RestController
@RequestMapping("/policy")
public class PolicyController {

    @Resource
    private FinanceFeignPlus financeFeignPlus;

    @ApiOperation("政策详情基本信息-skuCode维度")
    @GetMapping("/skuCode/policyDetail/base")
    @PreAuthorize("hasPermission(authenticated,'policy:skuCode:base')")
    public Result<SimpleSkuCodePolicyDetailResponse> skuCodePolicyDetail(@RequestParam("skuCode") String skuCode) {
        SkuCodePolicyDetailResponse response = financeFeignPlus.skuCodePolicyDetail(skuCode);
        return Result.success(BeanUtil.toBean(response,SimpleSkuCodePolicyDetailResponse.class));
    }

    @ApiOperation("修改政策变更接口")
    @PostMapping("/common/manager/actions")
    @PreAuthorize("hasPermission(authenticated,'policy:manager:actions')")
    public Result<CommonPolicyActionsResponse> commonPolicyManagerActions(@RequestBody List<CommonPolicyActionsRequest> request) {
        request.forEach(o -> {
            o.setOperatorId(UserUtils.getUser().getId().toString());
            o.setOperatorName(UserUtils.getUserName());
        });
        CommonPolicyActionsResponse response = financeFeignPlus.commonPolicyManagerActions(request);
        return Result.success(response);
    }
}