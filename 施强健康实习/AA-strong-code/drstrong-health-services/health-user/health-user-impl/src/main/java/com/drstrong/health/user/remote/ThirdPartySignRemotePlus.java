package com.drstrong.health.user.remote;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.ThirdPartyApiInformationVO;
import com.drstrong.health.third.party.remote.api.digitalmarketing.common.DigitalMarketingRemoteApi;
import com.drstrong.health.third.party.remote.api.sign.ThirdPartySignApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/4/1 14:04
 * @ClassName: ThirdPartySignRemotePlus
 * @Description : 三方签名plus
 */
@Component
@Slf4j
public class ThirdPartySignRemotePlus {

    @Resource
    private ThirdPartySignApi thirdPartySignApi;

    @Resource
    private DigitalMarketingRemoteApi digitalMarketingRemoteApi;

    public ThirdPartyApiInformationVO getInfoByApiKey(String apiKey) {
        log.info("根据ApiKey对应的第三方信息入参 apiKey:{}", apiKey);
        try {
            Result<ThirdPartyApiInformationVO> result = thirdPartySignApi.getInfoByApiKey(apiKey);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("根据ApiKey对应的第三方信息 报错 e:", e);
        }
        return null;
    }

    public ThirdPartyApiInformationVO getThirdPartyApiInformationByFlag(Integer thirdPartyFlag){
        log.info("根据thirdPartyFlag对应的第三方信息入参 thirdPartyFlag:{}", thirdPartyFlag);
        try {
            Result<ThirdPartyApiInformationVO> result = digitalMarketingRemoteApi.getThirdPartyApiInformationByFlag(thirdPartyFlag);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("根据thirdPartyFlag对应的第三方信息 报错 e:", e);
        }
        return null;
    }

}
