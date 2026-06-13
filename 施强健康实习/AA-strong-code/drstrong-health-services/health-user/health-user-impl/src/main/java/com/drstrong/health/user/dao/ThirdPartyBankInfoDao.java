package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.ThirdPartyBankInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ThirdPartyBankInfoDao extends BaseMapper<ThirdPartyBankInfoEntity> {
    ThirdPartyBankInfoEntity matchBankType(@Param("bankName") String bankName);

    ThirdPartyBankInfoEntity matchBankTypeV2(@Param("bankNamePrefix") String bankName, @Param("bankNameSuffix") String bankNameSuffix);
}
