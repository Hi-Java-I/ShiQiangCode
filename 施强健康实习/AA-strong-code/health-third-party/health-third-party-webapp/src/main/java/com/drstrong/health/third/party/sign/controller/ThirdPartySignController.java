package com.drstrong.health.third.party.sign.controller;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.ThirdPartyApiInformationVO;
import com.drstrong.health.third.party.sign.entity.mysql.ThirdPartyApiInformationEntity;
import com.drstrong.health.third.party.sign.service.ThirdPartyApiInformationService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.security.auth.message.AuthException;

/**
 * @Author Zan
 * @Create 2025/4/1 13:47
 * @ClassName: ThirdPartySignController
 * @Description : 针对表【third_party_api_information(第三方API信息表)】的Controller
 */
@RestController
@RequestMapping("/inner/sign")
public class ThirdPartySignController {

    @Resource
    private ThirdPartyApiInformationService thirdPartyApiInformationService;

    @ApiOperation(value = "根据ApiKey对应的第三方信息")
    @GetMapping("/getInfoByApiKey")
    public Result<ThirdPartyApiInformationVO> getInfoByApiKey(@RequestParam("apiKey") String apiKey) throws AuthException {
        ThirdPartyApiInformationEntity thirdPartyApiInformation = thirdPartyApiInformationService.getSecretByKey(apiKey);
        return Result.success(BeanUtil.copyProperties(thirdPartyApiInformation, ThirdPartyApiInformationVO.class));
    }
}
