package com.drstrong.health.user.service.bank.impl;

import com.drstrong.health.user.service.bank.IThirdPartyBankInfoService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class IThirdPartyBankInfoServiceImplTest {

    @Resource
    private IThirdPartyBankInfoService thirdPartyBankInfoService;

    @Test
    public void matchBankType() {
        String bankName = "中国邮政储蓄银行";
        String bankType = thirdPartyBankInfoService.matchBankType(bankName);
        System.out.println("=========="+bankType);
    }
}