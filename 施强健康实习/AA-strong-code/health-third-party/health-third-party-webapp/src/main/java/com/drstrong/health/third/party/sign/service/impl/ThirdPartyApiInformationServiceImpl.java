package com.drstrong.health.third.party.sign.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.sign.entity.mysql.ThirdPartyApiInformationEntity;
import com.drstrong.health.third.party.sign.mapper.ThirdPartyApiInformationMapper;
import com.drstrong.health.third.party.sign.service.ThirdPartyApiInformationService;
import com.google.common.collect.Sets;
import org.springframework.stereotype.Service;

import javax.security.auth.message.AuthException;
import java.util.Set;

/**
 * @author liuyi
 * @description 针对表【third_party_api_information(第三方API信息表)】的数据库操作Service实现
 * @createDate 2025-03-28 09:11:21
 */
@Service
public class ThirdPartyApiInformationServiceImpl extends ServiceImpl<ThirdPartyApiInformationMapper, ThirdPartyApiInformationEntity> implements ThirdPartyApiInformationService {
    @Override
    public ThirdPartyApiInformationEntity getSecretByKey(String apiKey) throws AuthException {
        LambdaQueryWrapper<ThirdPartyApiInformationEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ThirdPartyApiInformationEntity::getThirdPartyApiKey, apiKey)
                .eq(ThirdPartyApiInformationEntity::getThirdPartyEnable, 1)
                .eq(ThirdPartyApiInformationEntity::getDelFlag, 0);
        ThirdPartyApiInformationEntity entity = this.getOne(queryWrapper);
        if (entity == null) {
            throw new AuthException("invalid apiKey");
        }
        //如果当前时间大于失效时间则抛出异常
        if (DateUtil.compare(DateUtil.date(), entity.getExpireTime()) > 0) {
            throw new AuthException("apiKey expired");
        }
        if (StrUtil.isBlank(entity.getThirdPartyApiSecret())) {
            throw new AuthException("secret not exist");
        }
        return entity;
    }

    @Override
    public Set<String> getAllowedUriPatterns(String apiKey) {
        LambdaQueryWrapper<ThirdPartyApiInformationEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ThirdPartyApiInformationEntity::getThirdPartyApiKey, apiKey)
                .eq(ThirdPartyApiInformationEntity::getThirdPartyEnable, 1)
                .eq(ThirdPartyApiInformationEntity::getDelFlag, 0);
        ThirdPartyApiInformationEntity entity = this.getOne(queryWrapper);
        if (entity != null) {
            return Sets.newHashSet(entity.getUriPattern().split(","));
        }
        return Sets.newHashSet();
    }

    @Override
    public ThirdPartyApiInformationEntity getByThirdPartyFlag(Integer thirdPartyFlag) {
        if (thirdPartyFlag == null) {
            return null;
        }
        LambdaQueryWrapper<ThirdPartyApiInformationEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ThirdPartyApiInformationEntity::getThirdPartyFlag, thirdPartyFlag)
                .eq(ThirdPartyApiInformationEntity::getThirdPartyEnable, 1)
                .eq(ThirdPartyApiInformationEntity::getDelFlag, 0);
        return this.getOne(queryWrapper);
    }
}




