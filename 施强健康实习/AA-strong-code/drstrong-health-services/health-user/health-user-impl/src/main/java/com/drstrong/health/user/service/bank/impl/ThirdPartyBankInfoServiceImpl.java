package com.drstrong.health.user.service.bank.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.user.dao.ThirdPartyBankInfoDao;
import com.drstrong.health.user.entity.ThirdPartyBankInfoEntity;
import com.drstrong.health.user.service.bank.IThirdPartyBankInfoService;
import com.google.common.collect.Maps;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ThirdPartyBankInfoServiceImpl extends ServiceImpl<ThirdPartyBankInfoDao, ThirdPartyBankInfoEntity> implements IThirdPartyBankInfoService {

    /**
     * 特殊银行名称部分字段
     */
    private static final String SPECIAL_BANK_NAME = "农信";

    //映射map
    private static final Map<String, String> SPECIAL_BANK_NAMES_MAP = Maps.newHashMap();

    static {
        SPECIAL_BANK_NAMES_MAP.put("农信", "农村信用社");
    }


    @Override
    public String matchBankType(String bankName) {
        if (StrUtil.isBlank(bankName)){
            return "";
        }
        //先要判断农信是否属于SPECIAL_BANK_NAMES中，然后取出原来字符串中的去除农信的前缀，分别获取江西和农信两个字段
        if (bankName.endsWith(SPECIAL_BANK_NAME)) {
            // 截取特殊名称前的部分作为前缀
            String prefix = bankName.substring(0, bankName.length() - SPECIAL_BANK_NAME.length());
            // 获取映射后的全称
            String mappedName = SPECIAL_BANK_NAMES_MAP.get(SPECIAL_BANK_NAME);
            // 拼接前缀和映射名称
            ThirdPartyBankInfoEntity bankInfo = this.baseMapper.matchBankTypeV2(prefix, mappedName);
            return Objects.isNull(bankInfo) ? "" : bankInfo.getBankType();
        }
        ThirdPartyBankInfoEntity bankInfo = this.baseMapper.matchBankType(bankName);
        return Objects.isNull(bankInfo) ? "" : bankInfo.getBankType();
    }
}
