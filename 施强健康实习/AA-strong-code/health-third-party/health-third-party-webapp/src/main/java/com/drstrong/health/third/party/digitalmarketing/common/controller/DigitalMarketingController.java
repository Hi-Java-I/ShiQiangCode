package com.drstrong.health.third.party.digitalmarketing.common.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.ThirdPartyApiInformationVO;
import com.drstrong.health.third.party.digitalmarketing.common.service.IDigitalMarketingService;
import com.drstrong.health.third.party.model.digitalmarketing.common.request.CommonRegisterRequest;
import com.drstrong.health.third.party.model.digitalmarketing.common.response.DigitalMarketResult;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.ProjectRewardInfoRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.ProjectUserInfoRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.RegisterCheckRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.response.HuiYiDaoModel;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/inner/digital/marketing")
public class DigitalMarketingController {

    @Resource
    private IDigitalMarketingService digitalMarketingService;

    @PostMapping("/register")
    Result<DigitalMarketResult> register(@RequestBody CommonRegisterRequest commonRegisterRequest){
        return digitalMarketingService.register(commonRegisterRequest);
    }

    @PostMapping("/registerCheck")
    public Result<HuiYiDaoModel> registerCheck(@RequestBody RegisterCheckRequest registerCheckRequest) {
        return Result.success(digitalMarketingService.registerCheck(registerCheckRequest));
    }

    @PostMapping("/projectUserInfo")
    public Result<HuiYiDaoModel> projectUserInfo(@RequestBody ProjectUserInfoRequest projectUserInfoRequest) {
        return Result.success(digitalMarketingService.projectUserInfo(projectUserInfoRequest));
    }

    @PostMapping("/projectRewardInfo")
    public Result<HuiYiDaoModel> projectRewardInfo(@RequestBody ProjectRewardInfoRequest projectRewardInfoRequest) {
        return Result.success(digitalMarketingService.projectRewardInfo(projectRewardInfoRequest));
    }

    @GetMapping("/getThirdPartyApiInformationByFlag")
    Result<ThirdPartyApiInformationVO> getThirdPartyApiInformationByFlag(@RequestParam("thirdPartyFlag") Integer thirdPartyFlag){
        return Result.success(digitalMarketingService.getThirdPartyApiInformationByFlag(thirdPartyFlag));
    }
}
