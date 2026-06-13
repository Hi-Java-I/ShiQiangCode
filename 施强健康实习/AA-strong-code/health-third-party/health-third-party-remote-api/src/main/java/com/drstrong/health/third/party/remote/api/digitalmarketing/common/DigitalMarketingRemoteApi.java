package com.drstrong.health.third.party.remote.api.digitalmarketing.common;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;

import com.drstrong.health.common.vo.ThirdPartyApiInformationVO;
import com.drstrong.health.third.party.model.digitalmarketing.common.request.CommonRegisterRequest;
import com.drstrong.health.third.party.model.digitalmarketing.common.response.DigitalMarketResult;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.ProjectRewardInfoRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.ProjectUserInfoRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.RegisterCheckRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.response.HuiYiDaoModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/digital/marketing")
@Api(tags = "健康之路和慧医通API")
public interface DigitalMarketingRemoteApi {

    @ApiOperation(value = "健康之路/慧医道——用户注册接口")
    @PostMapping("/register")
    Result<DigitalMarketResult> register(@RequestBody CommonRegisterRequest commonRegisterRequest);

    @ApiOperation(value = "慧医道——用户注册结果查询接口")
    @PostMapping("/registerCheck")
    Result<HuiYiDaoModel> registerCheck(@RequestBody RegisterCheckRequest registerCheckRequest);

    @ApiOperation(value = "慧医道——用户加入项目，登录信息Token查询")
    @PostMapping("/projectUserInfo")
    Result<HuiYiDaoModel> projectUserInfo(@RequestBody ProjectUserInfoRequest projectUserInfoRequest);

    @ApiOperation(value = "慧医道——用户项目奖励待领取信息获取")
    @PostMapping("/projectRewardInfo")
    Result<HuiYiDaoModel> projectRewardInfo(@RequestBody ProjectRewardInfoRequest projectRewardInfoRequest);

    @ApiOperation(value = "根据flag查询三方信息")
    @GetMapping("/getThirdPartyApiInformationByFlag")
    Result<ThirdPartyApiInformationVO> getThirdPartyApiInformationByFlag(@RequestParam("thirdPartyFlag") Integer thirdPartyFlag);
}
