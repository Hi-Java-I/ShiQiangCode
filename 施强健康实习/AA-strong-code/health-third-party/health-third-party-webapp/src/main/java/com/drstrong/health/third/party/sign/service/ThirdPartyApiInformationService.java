package com.drstrong.health.third.party.sign.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.third.party.sign.entity.mysql.ThirdPartyApiInformationEntity;
import io.swagger.models.auth.In;

import javax.security.auth.message.AuthException;
import java.util.Set;

public interface ThirdPartyApiInformationService extends IService<ThirdPartyApiInformationEntity> {
    ThirdPartyApiInformationEntity getSecretByKey(String apiKey) throws AuthException;

    Set<String> getAllowedUriPatterns(String apiKey);

    ThirdPartyApiInformationEntity getByThirdPartyFlag(Integer thirdPartyFlag);

}
