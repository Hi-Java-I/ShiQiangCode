package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 合同协议模板编号枚举
 * @author gujiadi@cnstrong.cn
 * @date 2022/9/15
 */
@Getter
@AllArgsConstructor
public enum TemplateCodeEnum {

    PRIVACY_POLICY("A-YSZC","隐私政策"),
    SERVICE_AGREEMENT("A-FWXY","服务协议"),
    LICENSED_PHYSICIAN_MULTI_SITE_PRACTICE_AGREEMENT("A-ZYYSDDZYXY","执业医师多点执业协议"),
    LICENSE_COOPERATION_AGREEMENT("C-SQHZXY","授权合作协议"),
    AUTHORIZED_AGENCY_AGREEMENT("C-SQDLXY","授权代理协议"),
    MEDICAL_COOPERATION_AGREEMENT("C-YLHZXY","医疗合作协议"),
    RELATIVITY_CARD_AUTHORIZATION_AGREEMENT("C-SKZHBYZSMH","收款账户不一致说明函");

    private String code;
    private String name;

    public static String getNameByCode(String code) {
        return Arrays.stream(TemplateCodeEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(TemplateCodeEnum::getName).orElse("");
    }

}
