package com.drstrong.health.user.service.bank;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.ThirdPartyBankInfoEntity;

public interface IThirdPartyBankInfoService extends IService<ThirdPartyBankInfoEntity> {

    String matchBankType(String bankName);
}
